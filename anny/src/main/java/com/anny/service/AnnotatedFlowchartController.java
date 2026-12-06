package com.anny.service;

import com.anny.data.Database;
import com.anny.data.DatabaseStorage;
import com.anny.model.*;

import java.io.IOException;
import java.util.List;

/**
 * Processes 2.0 and 3.0: get the flowchart, annotate it, and save it.
 * No GUI code here. Methods that can fail return a String:
 *   null = it worked, otherwise = a friendly message the view can show.
 *
 * RULE 1 (a student only touches their own plan): every method takes the logged-in
 * StudentModel and looks the plan up through that student. No method accepts a plan ID,
 * so there is no way to reach somebody else's plan.
 *
 * Every call that can throw IllegalArgumentException from the model
 * (constructors and setters) is wrapped in try/catch here.
 */
public class AnnotatedFlowchartController {

    private static final String NO_PLAN = "You do not have a plan yet. Create one first.";

    private final Database db;
    private final DatabaseStorage storage;

    public AnnotatedFlowchartController(Database db, DatabaseStorage storage) {
        this.db = db;
        this.storage = storage;
    }

    // ---------- Getting the plan ----------

    /** The student's plan, or null if they have none yet. */
    public AnnotatedFlowchartModel getPlanFor(StudentModel student) {
        if (student == null) {
            return null;
        }
        return db.findPlanByStudent(student.getStudentID());
    }

    /** Official course details (requisites, units) for the course details window. */
    public CourseModel getCourse(String courseCode) {
        return db.findCourse(courseCode);
    }

    /** Creates the student's plan as a copy of their program's official flowchart. */
    public String createPlan(StudentModel student) {
        if (student == null) {
            return "Please log in first.";
        }
        if (getPlanFor(student) != null) {
            return "You already have a plan.";
        }
        FlowchartModel flowchart = db.findFlowchartByProgram(student.getProgram().getProgramID());
        if (flowchart == null) {
            return "No official flowchart was found for your program.";
        }
        try {
            AnnotatedFlowchartModel plan = new AnnotatedFlowchartModel(db.nextPlanID(), student,
                    flowchart, student.getStudentName() + "'s plan");
            for (FlowchartCourseModel fc : flowchart.getDefaultCourses()) {
                // Assumption: terms before the student's current term are already completed.
                boolean inThePast = isBefore(fc.getDefaultYear(), fc.getDefaultTerm(),
                        student.getStudentYear(), student.getStudentTerm());
                CourseStatus status = inThePast ? CourseStatus.COMPLETED : CourseStatus.PLANNED;
                plan.addCourse(new RegularAnnotatedCourse(db.nextAnnotatedCourseID(),
                        fc.getCourse(), fc.getDefaultYear(), fc.getDefaultTerm(), status));
            }
            plan.markSaved();
            db.addPlan(plan);

            return saveToDisk();
        } catch (IllegalArgumentException e) {
            return "Could not create the plan: " + e.getMessage();
        }
    }



    // ---------- Changing the plan ----------

    /** Moves a course only if the new placement is valid (Business Rule 4). */
    public String moveCourse(StudentModel student, String courseCode, int year, int term) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) {
            return NO_PLAN;
        }
        AnnotatedCourseModel course = plan.findCourse(courseCode);
        if (course == null) {
            return courseCode + " is not in your plan.";
        }
        try {
            return plan.moveCourse(course, year, term);   // null = moved, otherwise the reason
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    /** Adds a course from your program's flowchart as a regular course. */
    public String addCourse(StudentModel student, String courseCode, int year, int term,
                            CourseStatus status) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) {
            return NO_PLAN;
        }
        CourseModel course = db.findCourse(courseCode);
        if (course == null) {
            return "Course not found.";
        }
        if (!plan.getBaseFlowchart().containsCourse(course.getCourseCode())) {
            return course.getCourseCode() + " is not on your program's flowchart.";
        }
        try {
            plan.addCourse(new RegularAnnotatedCourse(db.nextAnnotatedCourseID(),
                    course, year, term, status));
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    /**
     * Credits a course already in the plan (for example, for a shiftee). It stays in the same
     * term as history but no longer counts toward the unit totals.
     */
    public String creditCourse(StudentModel student, String courseCode, String creditedFrom) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) {
            return NO_PLAN;
        }
        AnnotatedCourseModel existing = plan.findCourse(courseCode);
        if (existing == null) {
            return courseCode + " is not in your plan.";
        }
        try {
            // Build the new one first: if this throws, the plan is still untouched.
            CreditedAnnotatedCourse credited = new CreditedAnnotatedCourse(
                    db.nextAnnotatedCourseID(), existing.getCourse(),
                    existing.getYear(), existing.getTerm(), creditedFrom);
            plan.removeCourse(existing);
            plan.addCourse(credited);
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    public String removeCourse(StudentModel student, String courseCode) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) {
            return NO_PLAN;
        }
        AnnotatedCourseModel course = plan.findCourse(courseCode);
        if (course == null) {
            return courseCode + " is not in your plan.";
        }
        plan.removeCourse(course);
        return null;
    }

    public String setCourseStatus(StudentModel student, String courseCode, CourseStatus status) {
        AnnotatedFlowchartModel plan = getPlanFor(student);

        if (plan == null) {
            return NO_PLAN;
        }

        AnnotatedCourseModel course = plan.findCourse(courseCode);

        if (course == null) {
            return courseCode + " is not in your plan.";
        }

        try {
            plan.setCourseStatus(course, status);
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    public String setTermCourseStatuses(
        StudentModel student,
        int year,
        int term,
        CourseStatus status) {

        AnnotatedFlowchartModel plan = getPlanFor(student);

        if (plan == null) {
            return NO_PLAN;
        }

        try {
            plan.setCourseStatuses(
                plan.getCoursesForTerm(year, term),
                status
            );

            return null;

        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    public boolean undo(StudentModel student) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        return plan != null && plan.undo();
    }

    public boolean redo(StudentModel student) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        return plan != null && plan.redo();
    }

    public boolean canUndo(StudentModel student) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        return plan != null && plan.canUndo();
    }

    public boolean canRedo(StudentModel student) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        return plan != null && plan.canRedo();
    }

    public String setExtraYears(StudentModel student, int extraYears) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) {
            return NO_PLAN;
        }
        try {
            plan.setAnnotatedExtraYears(extraYears);
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    public String renamePlan(StudentModel student, String newName) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) {
            return NO_PLAN;
        }
        try {
            plan.setAnnotatedName(newName);
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    // ---------- Problems and saving ----------

    /** Every problem in the plan, to show as flags. Empty list = no problems. */
    public List<String> getProblems(StudentModel student) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) {
            return new java.util.ArrayList<>();
        }
        return plan.getAllProblems();
    }

    public String saveDraft(StudentModel student) {
        AnnotatedFlowchartModel plan = getPlanFor(student);

        if (plan == null) {
            return NO_PLAN;
        }

        plan.markSaved();

        try {
            storage.save(db);
            return null;
        } catch (IOException e) {
            return "Could not save your plan: " + e.getMessage();
        }
    }

    public String saveFinal(StudentModel student) {
        AnnotatedFlowchartModel plan = getPlanFor(student);

        if (plan == null) {
            return NO_PLAN;
        }

        List<String> problems = plan.getAllProblems();

        if (!problems.isEmpty()) {
            return "Fix these before saving the final plan:\n- "
                    + String.join("\n- ", problems);
        }

        plan.markSaved();

        try {
            storage.save(db);
            return null;
        } catch (IOException e) {
            return "Could not save your plan: " + e.getMessage();
        }
    }

    // ---------- Helper ----------
    // True if (y1, t1) comes strictly before (y2, t2).
    private static boolean isBefore(int y1, int t1, int y2, int t2) {
        return y1 < y2 || (y1 == y2 && t1 < t2);
    }

    private String saveToDisk() {
        try {
            storage.save(db);
            return null;
        } catch (IOException e) {
            return "Could not save your data: " + e.getMessage();
        }
    }
}