package com.anny.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A student's own copy of a flowchartt where they edit and save
 * One row of the ANNOTATED_FLOWCHART table, plus its list of placed courses
 *
 * The official FlowchartModel it is based on is never changed.
 */

public class AnnotatedFlowchartModel implements UnitBearing {

    private final int annotatedFlowchartID;
    private final StudentModel student;             // owner 
    private final FlowchartModel baseFlowchart;     // the official flowchart it is based on
    private String annotatedName;
    private boolean annotatedSaved;
    private int annotatedExtraYears;                // extra terms/years the student added
    private LocalDateTime annotatedUpdatedAt;

    private final ArrayList<AnnotatedCourseModel> courses = new ArrayList<AnnotatedCourseModel>();

    public AnnotatedFlowchartModel(int annotatedFlowchartID, StudentModel student,
                                   FlowchartModel baseFlowchart, String annotatedName) {
        if (student == null || baseFlowchart == null) {
            throw new IllegalArgumentException("A plan needs a student and a base flowchart.");
        }
        this.annotatedFlowchartID = annotatedFlowchartID;
        this.student = student;
        this.baseFlowchart = baseFlowchart;
        setAnnotatedName(annotatedName);
        this.annotatedSaved = false;
        this.annotatedExtraYears = 0;
        this.annotatedUpdatedAt = LocalDateTime.now();
    }






    // ---------- Getters ----------
    public int getAnnotatedFlowchartID() {
        return annotatedFlowchartID;
    }

    public StudentModel getStudent() {
        return student;
    }

    public FlowchartModel getBaseFlowchart() {
        return baseFlowchart;
    }

    public String getAnnotatedName() {
        return annotatedName;
    }

    public boolean isAnnotatedSaved() {
        return annotatedSaved;
    }

    public int getAnnotatedExtraYears() {
        return annotatedExtraYears;
    }

    public LocalDateTime getAnnotatedUpdatedAt() {
        return annotatedUpdatedAt;
    }




    // Update / Change Methods
    public void setAnnotatedName(String annotatedName) {
        if (annotatedName == null || annotatedName.isBlank()) {
            throw new IllegalArgumentException("Plan name cannot be empty.");
        }
        this.annotatedName = annotatedName.trim();
    }

    public void setAnnotatedExtraYears(int annotatedExtraYears) {
        if (annotatedExtraYears < 0) {
            throw new IllegalArgumentException("Extra years cannot be negative.");
        }
        this.annotatedExtraYears = annotatedExtraYears;
        touch();
    }

    /** Marks the current state as saved. Any later change makes it "unsaved" again */
    public void markSaved() {
        annotatedSaved = true;
        annotatedUpdatedAt = LocalDateTime.now();
    }

    // Called after every change to the plan, changes annotatedSaved to false to signify unsaved changes
    private void touch() {
        annotatedSaved = false;
        annotatedUpdatedAt = LocalDateTime.now();
    }








    // Methods for Courses in the Plan


    /** Finds a flexible slot in the official curriculum by its slot code. */
    public FlexibleCourseSlotModel findFlexibleSlot(String slotCode) {

        if (slotCode == null || slotCode.isBlank()) {
        return null;
    }

        for (FlexibleCourseSlotModel slot : baseFlowchart.getFlexibleSlots()) {
            if (slot.getSlotCode().equalsIgnoreCase(slotCode)) {
                return slot;
            }
        }

        return null;
    }

    /** Finds the course currently assigned to a flexible slot. */
    public AnnotatedCourseModel findCourseForFlexibleSlot(String slotCode) {

        for (AnnotatedCourseModel course : courses) {
            if (course.fulfillsFlexibleSlot()
                && course.getFlexibleSlotCode().equalsIgnoreCase(slotCode)) {
                    return course;
            }
        }

        return null;
    }

    /** Checks whether a flexible slot already has a selected course. */
    public boolean isFlexibleSlotFulfilled(String slotCode) {
        return findCourseForFlexibleSlot(slotCode) != null;
    }


    /** Read-only view, so other classes cannot edit the internal list. */
    public List<AnnotatedCourseModel> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    /** Adds a course WITHOUT checking placement (used to build the starting plan). */
    public void addCourse(AnnotatedCourseModel course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }
        if (findCourse(course.getCourse().getCourseCode()) != null) {
            throw new IllegalArgumentException(
                    course.getCourse().getCourseCode() + " is already in this plan.");
        }
        courses.add(course);
        touch();
    }

    public boolean removeCourse(AnnotatedCourseModel course) {
        boolean removed = courses.remove(course);
        if (removed) {
            touch();
        }
        return removed;
    }

    /** Returns the placed course with this course code, or null if there is none. */
    public AnnotatedCourseModel findCourse(String courseCode) {
        for (AnnotatedCourseModel ac : courses) {
            if (ac.getCourse().getCourseCode().equals(courseCode)) {
                return ac;
            }
        }
        return null;
    }

    /** A copy of the courses placed in one term. */
    public List<AnnotatedCourseModel> getCoursesForTerm(int year, int term) {
        List<AnnotatedCourseModel> result = new ArrayList<>();
        for (AnnotatedCourseModel ac : courses) {
            if (ac.getYear() == year && ac.getTerm() == term) {
                result.add(ac);
            }
        }
        return result;
    }








    // Unit calculations

    /** Total counted units of the whole plan. */
    @Override
    public int getCountedUnits() {
        int total = 0;
        for (AnnotatedCourseModel ac : courses) {
            total += ac.getCountedUnits();   // each subclass answers in its own way
        }
        return total;
    }

    /** Overloaded: counted units of one term only. */
    public int getCountedUnits(int year, int term) {
        int total = 0;
        for (AnnotatedCourseModel ac : getCoursesForTerm(year, term)) {
            total += ac.getCountedUnits();
        }
        return total;
    }






    

    /**
     * The following methods check whether placing this course in (year, term) is valid
     * Returns null if it is valid, otherwise a message saying the first problem
     * Covers: past terms, unit limit, prerequisites, corequisites
     */
    public String checkPlacement(AnnotatedCourseModel ac, int year, int term) {
        String code = ac.getCourse().getCourseCode();

        if (year < 1 || term < 1) {
            return "Year and term must be 1 or higher.";
        }

        // Not in a past term (a completed course is allowed to be in the past).
        if (ac.getStatus() != CourseStatus.COMPLETED
                && isBefore(year, term, student.getStudentYear(), student.getStudentTerm())) {
            return code + " cannot be placed in a past term.";
        }

        // Within the unit limit.
        int unitsInTarget = getCountedUnits(year, term);
        boolean alreadyThere = courses.contains(ac) && ac.getYear() == year && ac.getTerm() == term;
        if (alreadyThere) {
            unitsInTarget -= ac.getCountedUnits();   // don't count it twice
        }
        int limit = student.getMaxUnitsPerTerm();
        if (unitsInTarget + ac.getCountedUnits() > limit) {
            return "Placing " + code + " here would pass the limit of " + limit + " units.";
        }



        // Requisites. NOTE: SOFT is treated like HARD here. Change it if your school's rule differs.
        for (CourseRequisiteModel req : ac.getCourse().getRequisites()) {
            String reqCode = req.getRequiredCourse().getCourseCode();
            AnnotatedCourseModel required = findCourse(reqCode);
            if (required == null) {
                return code + " needs " + reqCode + ", which is not in your plan.";
            }
            boolean earlier = isBefore(required.getYear(), required.getTerm(), year, term);
            boolean sameTerm = required.getYear() == year && required.getTerm() == term;
            if (req.getRequisiteType() == RequisiteType.CO) {
                if (!earlier && !sameTerm) {
                    return code + " must be taken together with or after " + reqCode + ".";
                }
            } else if (!earlier) {
                return code + " must come in a later term than " + reqCode + ".";
            }
        }
        return null;
    }


    public boolean isValidPlacement(AnnotatedCourseModel ac, int year, int term) {
        return checkPlacement(ac, year, term) == null;
    }







    /**
     * Moves a course only if the new placement is valid 
     * Returns null if it moved, otherwise the reason it did not
     */
    public String moveCourse(AnnotatedCourseModel ac, int year, int term) {
        if (!courses.contains(ac)) {
            return "That course is not in this plan.";
        }
        String problem = checkPlacement(ac, year, term);
        if (problem != null) {
            return problem;
        }
        ac.moveTo(year, term);
        touch();
        return null;
    }




    /**
     * Checks every course where it currently sits and lists all the problems
     * Moving one course can break another (for example, its prerequisite), and this shows it
     * It also flags any term that is still being planned or taken but has fewer units
     * than the flowchart's minimum (that term would not count as a valid term)
     */
    public List<String> getAllProblems() {
        List<String> problems = new ArrayList<>();
        for (AnnotatedCourseModel ac : courses) {
            String problem = checkPlacement(ac, ac.getYear(), ac.getTerm());
            if (problem != null) {
                problems.add(problem);
            }
        }

        // Minimum units per term, checks the whole plan and not per placement
        List<String> checkedTerms = new ArrayList<>();

        for (AnnotatedCourseModel ac : courses) {
            if (ac.getStatus() != CourseStatus.COMPLETED) {

                String key = ac.getYear() + "-" + ac.getTerm();

                if (!checkedTerms.contains(key)) {

                    checkedTerms.add(key);

                    int units = getCountedUnits(ac.getYear(), ac.getTerm());
                    int min = baseFlowchart.getFlowchartMinUnits();

                    if (units < min) {
                        problems.add("Year " + ac.getYear() + " Term " + ac.getTerm() + " has only "
                                + units + " units; the minimum is " + min + ".");
                    }
                }
            }
        }
        return problems;
    }




    /** True if no course in the plan has a problem */
    public boolean isValid() {
        return getAllProblems().isEmpty();
    }

    // True if (y1, t1) comes strictly before (y2, t2)
    private static boolean isBefore(int y1, int t1, int y2, int t2) {
        return y1 < y2 || (y1 == y2 && t1 < t2);
    }
}
