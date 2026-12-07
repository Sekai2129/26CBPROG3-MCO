package com.anny.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A student's own copy of a flowchart where they edit and save.
 * One row of the ANNOTATED_FLOWCHART table, plus its list of placed courses.
 *
 */
public class AnnotatedFlowchartModel implements UnitBearing {

    private final int annotatedFlowchartID;
    private final StudentModel student;
    private final FlowchartModel baseFlowchart;
    private String annotatedName;
    private boolean annotatedSaved;
    private int annotatedExtraYears;
    private LocalDateTime annotatedUpdatedAt;

    private final ArrayList<AnnotatedCourseModel> courses = new ArrayList<>();

    private final ArrayList<PlanState> undoHistory = new ArrayList<>();
    private final ArrayList<PlanState> redoHistory = new ArrayList<>();

    private static final int MAX_HISTORY = 50;

    public AnnotatedFlowchartModel(
            int annotatedFlowchartID,
            StudentModel student,
            FlowchartModel baseFlowchart,
            String annotatedName) {

        if (student == null || baseFlowchart == null) {
            throw new IllegalArgumentException(
                    "A plan needs a student and a base flowchart.");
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

    // ---------- Update / Change Methods ----------

    public void setAnnotatedName(String annotatedName) {
        if (annotatedName == null || annotatedName.isBlank()) {
            throw new IllegalArgumentException("Plan name cannot be empty.");
        }

        if (this.annotatedName != null
                && this.annotatedName.equals(annotatedName.trim())) {
            return;
        }

        if (this.annotatedName != null) {
            recordHistory();
        }

        this.annotatedName = annotatedName.trim();

        if (undoHistory.size() > 0) {
            touch();
        }
    }

    public void setAnnotatedExtraYears(int annotatedExtraYears) {
        if (this.annotatedExtraYears == annotatedExtraYears) {
            return;
        }

        recordHistory();
        this.annotatedExtraYears = annotatedExtraYears;
        touch();
    }

    /** Marks the current state as saved. */
    public void markSaved() {
        annotatedSaved = true;
        annotatedUpdatedAt = LocalDateTime.now();
    }

    public void restoreSavedState(boolean saved, LocalDateTime updatedAt) {
        this.annotatedSaved = saved;
        this.annotatedUpdatedAt = updatedAt;
    }

    /** Marks the plan as having unsaved changes. */
    private void touch() {
        annotatedSaved = false;
        annotatedUpdatedAt = LocalDateTime.now();
    }

    // ---------- Undo / Redo ----------

    private void recordHistory() {
        undoHistory.add(new PlanState(this));

        if (undoHistory.size() > MAX_HISTORY) {
            undoHistory.remove(0);
        }

        redoHistory.clear();
    }

    private void restoreState(PlanState state) {
        courses.clear();

        for (CourseState courseState : state.courseStates) {
            AnnotatedCourseModel course = courseState.course;

            course.moveTo(courseState.year, courseState.term);
            course.setStatus(courseState.status);

            courses.add(course);
        }

        annotatedExtraYears = state.extraYears;
        annotatedName = state.name;

        touch();
    }

    public boolean canUndo() {
        return !undoHistory.isEmpty();
    }

    public boolean canRedo() {
        return !redoHistory.isEmpty();
    }

    public boolean undo() {
        if (!canUndo()) {
            return false;
        }

        redoHistory.add(new PlanState(this));

        PlanState previous = undoHistory.remove(undoHistory.size() - 1);
        restoreState(previous);

        return true;
    }

    public boolean redo() {
        if (!canRedo()) {
            return false;
        }

        undoHistory.add(new PlanState(this));

        PlanState next = redoHistory.remove(redoHistory.size() - 1);
        restoreState(next);

        return true;
    }

    // ---------- Course Lookup ----------

    /** Finds a course in this plan by its course code. */
    public AnnotatedCourseModel findCourse(String courseCode) {
        if (courseCode == null || courseCode.isBlank()) {
            return null;
        }

        for (AnnotatedCourseModel course : courses) {
            if (course.getCourse().getCourseCode()
                    .equalsIgnoreCase(courseCode.trim())) {
                return course;
            }
        }

        return null;
    }

    // ---------- Course Status ----------

    /** Updates one course's status and records the change for undo. */
    public void setCourseStatus(
            AnnotatedCourseModel course,
            CourseStatus status) {

        if (course == null || !courses.contains(course) || status == null) {
            throw new IllegalArgumentException("Invalid course status update.");
        }

        if (course.getStatus() == status) {
            return;
        }

        recordHistory();
        course.setStatus(status);
        touch();
    }

    /** Updates the status of multiple courses as one history action. */
    public void setCourseStatuses(
            List<AnnotatedCourseModel> selectedCourses,
            CourseStatus status) {

        if (selectedCourses == null || status == null) {
            throw new IllegalArgumentException("Invalid course status update.");
        }

        boolean hasChanges = false;

        for (AnnotatedCourseModel course : selectedCourses) {
            if (course != null
                    && courses.contains(course)
                    && course.getStatus() != status) {
                hasChanges = true;
                break;
            }
        }

        if (!hasChanges) {
            return;
        }

        recordHistory();

        for (AnnotatedCourseModel course : selectedCourses) {
            if (course != null && courses.contains(course)) {
                course.setStatus(status);
            }
        }

        touch();
    }

    // ---------- Flexible Course Slots ----------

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

    // ---------- Course Collection ----------

    /** Read-only view, so other classes cannot edit the internal list. */
    public List<AnnotatedCourseModel> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    /** Adds an ordinary course without checking placement. */
    public void addCourse(AnnotatedCourseModel course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }

        if (course.fulfillsFlexibleSlot()) {
            throw new IllegalArgumentException(
                    "Use addCourseForFlexibleSlot() for flexible GE courses.");
        }

        if (findCourse(course.getCourse().getCourseCode()) != null) {
            throw new IllegalArgumentException(
                    course.getCourse().getCourseCode() + " is already in this plan.");
        }

        recordHistory();
        courses.add(course);
        touch();
    }

    /** Adds a selected GE course to fulfill a flexible curriculum slot. */
    public void addCourseForFlexibleSlot(AnnotatedCourseModel course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }

        String slotCode = course.getFlexibleSlotCode();

        if (slotCode == null || slotCode.isBlank()) {
            throw new IllegalArgumentException(
                    "The course is not assigned to a flexible slot.");
        }

        FlexibleCourseSlotModel slot = findFlexibleSlot(slotCode);

        if (slot == null) {
            throw new IllegalArgumentException(
                    slotCode + " does not exist in this curriculum.");
        }

        if (!slot.isEligible(course.getCourse())) {
            throw new IllegalArgumentException(
                    course.getCourse().getCourseCode()
                    + " is not an eligible course for " + slotCode + ".");
        }

        if (isFlexibleSlotFulfilled(slotCode)) {
            throw new IllegalArgumentException(
                    slotCode + " already has a selected course.");
        }

        if (findCourse(course.getCourse().getCourseCode()) != null) {
            throw new IllegalArgumentException(
                    course.getCourse().getCourseCode()
                    + " is already in this plan.");
        }

        recordHistory();
        courses.add(course);
        touch();
    }

    public void assignCourseToFlexibleSlot(AnnotatedCourseModel newCourse) {
        if (newCourse == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }

        String slotCode = newCourse.getFlexibleSlotCode();

        if (slotCode == null || slotCode.isBlank()) {
            throw new IllegalArgumentException(
                "The course must belong to a flexible GE slot."
            );
        }

        FlexibleCourseSlotModel slot = findFlexibleSlot(slotCode);

        if (slot == null) {
            throw new IllegalArgumentException(
                "Flexible GE slot not found."
            );
        }

        if (!slot.isEligible(newCourse.getCourse())) {
            throw new IllegalArgumentException(
                "This course is not eligible for the selected slot."
            );
        }

        AnnotatedCourseModel current =
            findCourseForFlexibleSlot(slotCode);

        if (current != null
                && current.getCourse().getCourseCode().equalsIgnoreCase(
                    newCourse.getCourse().getCourseCode())) {
            throw new IllegalArgumentException(
                "This course is already assigned to the selected slot."
            );
        }

        for (AnnotatedCourseModel existing : courses) {

            if (existing == current) {
                continue;
            }

            if (existing.getCourse().getCourseCode().equalsIgnoreCase(
                    newCourse.getCourse().getCourseCode())) {
                throw new IllegalArgumentException(
                    "This course is already in your plan."
                );
            }
        }

        recordHistory();

        if (current != null) {
            courses.remove(current);
        }

        courses.add(newCourse);
        touch();
    }

    public boolean removeCourse(AnnotatedCourseModel course) {
        if (course == null || !courses.contains(course)) {
            return false;
        }

        recordHistory();
        courses.remove(course);
        touch();

        return true;
    }

    /** A copy of the courses placed in one term. */
    public List<AnnotatedCourseModel> getCoursesForTerm(int year, int term) {
        List<AnnotatedCourseModel> result = new ArrayList<>();

        for (AnnotatedCourseModel course : courses) {
            if (course.getYear() == year && course.getTerm() == term) {
                result.add(course);
            }
        }

        return result;
    }

    // ---------- History State ----------

    private static class CourseState {
        private final AnnotatedCourseModel course;
        private final int year;
        private final int term;
        private final CourseStatus status;

        private CourseState(AnnotatedCourseModel course) {
            this.course = course;
            this.year = course.getYear();
            this.term = course.getTerm();
            this.status = course.getStatus();
        }
    }

    private static class PlanState {
        private final ArrayList<CourseState> courseStates = new ArrayList<>();
        private final int extraYears;
        private final String name;

        private PlanState(AnnotatedFlowchartModel plan) {
            for (AnnotatedCourseModel course : plan.courses) {
                courseStates.add(new CourseState(course));
            }

            extraYears = plan.annotatedExtraYears;
            name = plan.annotatedName;
        }
    }

    // ---------- Unit Calculations ----------

    /** Total counted units of the whole plan. */
    @Override
    public int getCountedUnits() {
        int total = 0;

        for (AnnotatedCourseModel course : courses) {
            total += course.getCountedUnits();
        }

        return total;
    }

    /** Counted units of one term only. */
    public int getCountedUnits(int year, int term) {
        int total = 0;

        for (AnnotatedCourseModel course : getCoursesForTerm(year, term)) {
            total += course.getCountedUnits();
        }

        return total;
    }

    // ---------- Placement Validation ----------

    /**
     * Checks whether placing this course in (year, term) is valid.
     * Returns null if valid, otherwise a message describing the first problem.
     */
    public String checkPlacement(AnnotatedCourseModel ac, int year, int term) {
        String code = ac.getCourse().getCourseCode();

        if (year < 1 || term < 1) {
            return "Year and term must be 1 or higher.";
        }

        // Not in a past term. A completed course is allowed to be in the past.
        if (ac.getStatus() != CourseStatus.COMPLETED
                && isBefore(year, term,
                        student.getStudentYear(), student.getStudentTerm())) {
            return code + " cannot be placed in a past term.";
        }

        // Within the unit limit.
        int unitsInTarget = getCountedUnits(year, term);

        boolean alreadyThere = courses.contains(ac)
                && ac.getYear() == year
                && ac.getTerm() == term;

        if (alreadyThere) {
            unitsInTarget -= ac.getCountedUnits();
        }

        int limit = student.getMaxUnitsPerTerm();

        if (unitsInTarget + ac.getCountedUnits() > limit) {
            return "Placing " + code
                    + " here would pass the limit of " + limit + " units.";
        }

        // Requisite validation.
        for (CourseRequisiteModel req : ac.getCourse().getRequisites()) {
            String reqCode = req.getRequiredCourse().getCourseCode();
            AnnotatedCourseModel required = findCourse(reqCode);

            if (required == null) {
                return code + " needs " + reqCode
                        + ", which is not in your plan.";
            }

            boolean earlier = isBefore(
                    required.getYear(), required.getTerm(), year, term);

            boolean sameTerm = required.getYear() == year
                    && required.getTerm() == term;

            CourseStatus requiredStatus = required.getStatus();

            if (req.getRequisiteType() == RequisiteType.HARD) {
                if (!earlier || requiredStatus != CourseStatus.COMPLETED) {
                    return code + " requires " + reqCode
                            + " to be completed in an earlier term.";
                }

            } else if (req.getRequisiteType() == RequisiteType.SOFT) {
                if (!earlier
                        || (requiredStatus != CourseStatus.TAKING
                        && requiredStatus != CourseStatus.COMPLETED)) {
                    return code + " requires " + reqCode
                            + " to be taken or completed in an earlier term.";
                }

            } else if (req.getRequisiteType() == RequisiteType.CO) {
                if (!sameTerm
                        && !(earlier && requiredStatus == CourseStatus.COMPLETED)) {
                    return code + " requires " + reqCode
                            + " to be taken in the same term or completed earlier.";
                }
            }
        }

        return null;
    }

    public boolean isValidPlacement(AnnotatedCourseModel ac, int year, int term) {
        return checkPlacement(ac, year, term) == null;
    }

    /**
     * Checks whether this course is involved in a broken
     * prerequisite or corequisite placement.
     */
    public boolean hasInvalidRequisiteRelationship(AnnotatedCourseModel ac) {
        if (ac == null || !courses.contains(ac)) {
            return false;
        }

        String courseCode = ac.getCourse().getCourseCode();

        // Check this course's own prerequisite placements.
        for (CourseRequisiteModel req : ac.getCourse().getRequisites()) {
            AnnotatedCourseModel required = findCourse(
                    req.getRequiredCourse().getCourseCode());

            if (required == null) {
                return true;
            }

            if (!isRequisitePositionValid(
                    required, ac, req.getRequisiteType())) {
                return true;
            }
        }

        // Check courses that depend on this course.
        for (AnnotatedCourseModel dependent : courses) {
            for (CourseRequisiteModel req : dependent.getCourse().getRequisites()) {
                if (req.getRequiredCourse().getCourseCode()
                        .equalsIgnoreCase(courseCode)) {

                    if (!isRequisitePositionValid(
                            ac, dependent, req.getRequisiteType())) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /**
     * Checks the positions of two related courses.
     * Status requirements are handled separately by checkPlacement().
     */
    private boolean isRequisitePositionValid(
            AnnotatedCourseModel required,
            AnnotatedCourseModel dependent,
            RequisiteType type) {

        boolean earlier = isBefore(
                required.getYear(),
                required.getTerm(),
                dependent.getYear(),
                dependent.getTerm());

        boolean sameTerm = required.getYear() == dependent.getYear()
                && required.getTerm() == dependent.getTerm();

        if (type == RequisiteType.HARD || type == RequisiteType.SOFT) {
            return earlier;
        }

        if (type == RequisiteType.CO) {
            return earlier || sameTerm;
        }

        return true;
    }

    /** Returns the courses required by the selected course. */
    public List<AnnotatedCourseModel> getPrerequisiteCourses(
            AnnotatedCourseModel ac) {

        List<AnnotatedCourseModel> result = new ArrayList<>();

        if (ac == null) {
            return result;
        }

        for (CourseRequisiteModel req : ac.getCourse().getRequisites()) {
            AnnotatedCourseModel required = findCourse(
                    req.getRequiredCourse().getCourseCode());

            if (required != null && !result.contains(required)) {
                result.add(required);
            }
        }

        return result;
    }

    /**
     * Returns all courses that directly or indirectly depend
     * on the selected course.
     */
    public List<AnnotatedCourseModel> getDependentCourses(
            AnnotatedCourseModel ac) {

        List<AnnotatedCourseModel> result = new ArrayList<>();

        if (ac == null) {
            return result;
        }

        findAllDependentCourses(ac, result);

        return result;
    }

    /** Recursively finds courses that depend on the given course. */
    private void findAllDependentCourses(
            AnnotatedCourseModel ac,
            List<AnnotatedCourseModel> result) {

        String courseCode = ac.getCourse().getCourseCode();

        for (AnnotatedCourseModel dependent : courses) {
            if (dependent == ac || result.contains(dependent)) {
                continue;
            }

            boolean dependsOnCourse = false;

            for (CourseRequisiteModel req : dependent.getCourse().getRequisites()) {
                if (req.getRequiredCourse().getCourseCode()
                        .equalsIgnoreCase(courseCode)) {
                    dependsOnCourse = true;
                    break;
                }
            }

            if (dependsOnCourse) {
                result.add(dependent);
                findAllDependentCourses(dependent, result);
            }
        }
    }

    // ---------- Moving Courses ----------

    /**
     * Moves a course to the selected year and term.
     * Placement problems are allowed and will be displayed as warnings.
     */
    public String moveCourse(AnnotatedCourseModel ac, int year, int term) {
        if (!courses.contains(ac)) {
            return "That course is not in this plan.";
        }

        if (year < 1 || term < 1 || term > 3) {
            return "Invalid year or term.";
        }

        if (ac.getYear() == year && ac.getTerm() == term) {
            return null;
        }

        recordHistory();
        ac.moveTo(year, term);
        touch();

        return null;
    }

    // ---------- Plan Problems ----------

    /**
     * Checks every course where it currently sits and lists all the problems.
     * Moving one course can break another, for example its prerequisite.
     * Also flags terms that are below the flowchart's minimum units.
     */
    public List<String> getAllProblems() {
        List<String> problems = new ArrayList<>();

        for (AnnotatedCourseModel ac : courses) {
            String problem = checkPlacement(ac, ac.getYear(), ac.getTerm());

            if (problem != null) {
                problems.add(problem);
            }
        }

        // Minimum units per term.
        List<String> checkedTerms = new ArrayList<>();

        for (AnnotatedCourseModel ac : courses) {
            if (ac.getStatus() != CourseStatus.COMPLETED) {
                String key = ac.getYear() + "-" + ac.getTerm();

                if (!checkedTerms.contains(key)) {
                    checkedTerms.add(key);

                    int units = getCountedUnits(ac.getYear(), ac.getTerm());
                    int min = baseFlowchart.getFlowchartMinUnits();

                    if (units < min) {
                        problems.add("Year " + ac.getYear()
                                + " Term " + ac.getTerm()
                                + " has only " + units
                                + " units; the minimum is " + min + ".");
                    }
                }
            }
        }

        return problems;
    }

    /** True if no course in the plan has a problem. */
    public boolean isValid() {
        return getAllProblems().isEmpty();
    }

    // ---------- Helper ----------

    /** True if (y1, t1) comes strictly before (y2, t2). */
    private static boolean isBefore(
            int y1, int t1, int y2, int t2) {
        return y1 < y2 || (y1 == y2 && t1 < t2);
    }
}
