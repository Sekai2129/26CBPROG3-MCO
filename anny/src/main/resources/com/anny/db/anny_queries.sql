

-- R1. Student Flowchart Summary
-- Purpose:
--   Gives advisers a one-row-per-student view of flowchart state, course counts by
--   status, academic units, and completion percentage. Students without a plan
--   are still shown so that follow-up can be targeted.

SELECT
    s.student_id,
    s.university_id,
    s.student_name,
    s.student_type,
    p.program_code,
    af.annotated_flowchart_id AS plan_id,
    CASE
        WHEN af.annotated_flowchart_id IS NULL THEN 'NO PLAN'
        WHEN af.annotated_saved = 1 THEN 'SAVED'
        ELSE 'DRAFT'
    END AS plan_state,
    COUNT(ac.ac_id) AS total_courses,
    COALESCE(SUM(ac.ac_annotated_status = 'COMPLETED'), 0) AS completed,
    COALESCE(SUM(ac.ac_annotated_status = 'TAKING'), 0) AS taking,
    COALESCE(SUM(ac.ac_annotated_status = 'PLANNED'), 0) AS planned,
    COALESCE(SUM(COALESCE(ac.ac_custom_academic_units, c.academic_units)), 0)
        AS academic_units,
    ROUND(
        100 * SUM(ac.ac_annotated_status = 'COMPLETED')
        / NULLIF(COUNT(ac.ac_id), 0),
        1
    ) AS completed_pct
FROM student s
JOIN program p
    ON p.program_id = s.program_id
LEFT JOIN annotated_flowchart af
    ON af.student_id = s.student_id
LEFT JOIN annotated_course ac
    ON ac.annotated_flowchart_id = af.annotated_flowchart_id
LEFT JOIN course c
    ON c.course_id = ac.course_id
GROUP BY
    s.student_id,
    s.university_id,
    s.student_name,
    s.student_type,
    p.program_code,
    af.annotated_flowchart_id,
    af.annotated_saved
ORDER BY s.student_id;


-- R2. Current Academic-Year Term Load Audit
-- Purpose:
--   Checks the student's current-year terms for overload (> 23 academic units)
--   or light load (< 12 academic units). Advisers use this to catch terms that
--   need resequencing before the student registers.

SELECT
    s.university_id,
    s.student_name,
    ac.ac_annotated_year AS year_level,
    ac.ac_annotated_term AS term,
    COUNT(*) AS course_count,
    SUM(COALESCE(ac.ac_custom_academic_units, c.academic_units))
        AS academic_units,
    SUM(COALESCE(ac.ac_custom_non_academic_units, c.non_academic_units))
        AS non_academic_units,
    CASE
        WHEN SUM(COALESCE(ac.ac_custom_academic_units, c.academic_units)) > 23
            THEN 'OVERLOAD'
        WHEN SUM(COALESCE(ac.ac_custom_academic_units, c.academic_units)) < 12
            THEN 'LIGHT LOAD'
        ELSE 'NORMAL'
    END AS load_status
FROM annotated_course ac
JOIN annotated_flowchart af
    ON af.annotated_flowchart_id = ac.annotated_flowchart_id
JOIN student s
    ON s.student_id = af.student_id
LEFT JOIN course c
    ON c.course_id = ac.course_id
WHERE af.annotated_saved = 1
  AND ac.ac_annotated_year = s.student_year
GROUP BY
    s.university_id,
    s.student_name,
    ac.ac_annotated_year,
    ac.ac_annotated_term
ORDER BY s.university_id, ac.ac_annotated_term;


-- R3. Current-Term Hard-Prerequisite Readiness
-- Purpose:
--   For the student's current year/term, lists every hard prerequisite and
--   whether it is already COMPLETED. This answers: "Can the student safely take
--   the courses in the current term?"

SELECT
    s.university_id,
    s.student_name,
    c.course_code AS current_course,
    ac.ac_annotated_status AS course_status,
    req.course_code AS hard_prerequisite,
    pre.ac_annotated_status AS prerequisite_status,
    CASE
        WHEN pre.ac_annotated_status = 'COMPLETED' THEN 'READY'
        WHEN pre.ac_id IS NULL THEN 'MISSING PREREQUISITE'
        ELSE 'AT RISK'
    END AS readiness
FROM annotated_course ac
JOIN annotated_flowchart af
    ON af.annotated_flowchart_id = ac.annotated_flowchart_id
JOIN student s
    ON s.student_id = af.student_id
JOIN course c
    ON c.course_id = ac.course_id
JOIN course_requisite cr
    ON cr.course_id = ac.course_id
   AND cr.requisite_type = 'HARD'
JOIN course req
    ON req.course_id = cr.required_course_id
LEFT JOIN annotated_course pre
    ON pre.annotated_flowchart_id = ac.annotated_flowchart_id
   AND pre.course_id = cr.required_course_id
WHERE af.annotated_saved = 1
  AND ac.ac_annotated_status IN ('PLANNED', 'TAKING')
  AND ac.ac_annotated_year = s.student_year
  AND ac.ac_annotated_term = s.student_term
ORDER BY s.university_id, c.course_code, req.course_code;


-- R4. Student Pace vs. Curriculum
-- Purpose:
--   Compares the academic units the student SHOULD have completed (all fixed
--   flowchart courses before the student's current year/term) with the units
--   actually marked COMPLETED. Negative variance means the student is behind.
SELECT
    s.university_id,
    s.student_name,
    s.student_year,
    s.student_term,
    COALESCE(exp.expected_courses, 0) AS expected_courses,
    COALESCE(exp.expected_units, 0) AS expected_academic_units,
    COALESCE(done.completed_courses, 0) AS completed_courses,
    COALESCE(done.completed_units, 0) AS completed_academic_units,
    COALESCE(done.completed_units, 0) - COALESCE(exp.expected_units, 0)
        AS unit_variance,
    CASE
        WHEN COALESCE(done.completed_units, 0) < COALESCE(exp.expected_units, 0)
            THEN 'BEHIND'
        WHEN COALESCE(done.completed_units, 0) > COALESCE(exp.expected_units, 0)
            THEN 'AHEAD'
        ELSE 'ON TRACK'
    END AS pace_status
FROM student s
JOIN annotated_flowchart af
    ON af.student_id = s.student_id
   AND af.annotated_saved = 1
LEFT JOIN (
    SELECT
        s2.student_id,
        SUM(c.academic_units) AS expected_units,
        COUNT(*) AS expected_courses
    FROM student s2
    JOIN flowchart f
        ON f.program_id = s2.program_id
       AND f.verification_status = 'VERIFIED'
    JOIN flowchart_course fc
        ON fc.flowchart_id = f.flowchart_id
    JOIN course c
        ON c.course_id = fc.course_id
    WHERE fc.default_year < s2.student_year
       OR (fc.default_year = s2.student_year
           AND fc.default_term < s2.student_term)
    GROUP BY s2.student_id
) exp
    ON exp.student_id = s.student_id
LEFT JOIN (
    SELECT
        af2.student_id,
        SUM(COALESCE(ac.ac_custom_academic_units, c.academic_units))
            AS completed_units,
        COUNT(*) AS completed_courses
    FROM annotated_flowchart af2
    JOIN annotated_course ac
        ON ac.annotated_flowchart_id = af2.annotated_flowchart_id
    LEFT JOIN course c
        ON c.course_id = ac.course_id
    WHERE ac.ac_annotated_status = 'COMPLETED'
    GROUP BY af2.student_id
) done
    ON done.student_id = s.student_id
ORDER BY s.student_id;


-- R5. Course Demand Forecast (Next Academic Year)
-- Purpose:
--   Counts how many students plan to take each course in each term of Year 2,
--   and the total academic-unit demand. This supports section planning and
--   faculty/room allocation for the next academic year.

SELECT
    ac.ac_annotated_year AS planned_year,
    ac.ac_annotated_term AS planned_term,
    c.course_code,
    c.course_title,
    COUNT(DISTINCT af.student_id) AS students_planning,
    SUM(c.academic_units) AS unit_demand
FROM annotated_course ac
JOIN annotated_flowchart af
    ON af.annotated_flowchart_id = ac.annotated_flowchart_id
JOIN course c
    ON c.course_id = ac.course_id
WHERE af.annotated_saved = 1
  AND ac.ac_annotated_status IN ('PLANNED', 'TAKING')
  AND ac.ac_annotated_year = 2
GROUP BY
    ac.ac_annotated_year,
    ac.ac_annotated_term,
    c.course_code,
    c.course_title
ORDER BY
    planned_year,
    planned_term,
    students_planning DESC,
    c.course_code;


-- R6. Flexible GE Slot Utilization & Coverage
-- Purpose:
--   Shows every flexible GE slot in the BSCS flowchart, how many eligible
--   courses it accepts, and how many students have actually assigned a course.
--   Unassigned slots are a curriculum-advising follow-up item.

SELECT
    fs.slot_code,
    fs.slot_title,
    fs.default_year,
    fs.default_term,
    COUNT(DISTINCT fsc.course_id) AS eligible_courses,
    COUNT(DISTINCT ac.ac_id) AS assigned_placements,
    COUNT(DISTINCT CASE WHEN ac.ac_id IS NOT NULL THEN af.student_id END)
        AS students_with_assignment
FROM flowchart_flexible_slot fs
LEFT JOIN flexible_slot_course fsc
    ON fsc.flowchart_id = fs.flowchart_id
   AND fsc.slot_code = fs.slot_code
LEFT JOIN annotated_flowchart af
    ON af.flowchart_id = fs.flowchart_id
LEFT JOIN annotated_course ac
    ON ac.annotated_flowchart_id = af.annotated_flowchart_id
   AND ac.ac_flexible_slot_code = fs.slot_code
WHERE fs.flowchart_id = 125
GROUP BY
    fs.slot_code,
    fs.slot_title,
    fs.default_year,
    fs.default_term
ORDER BY
    fs.default_year,
    fs.default_term,
    fs.slot_code;
