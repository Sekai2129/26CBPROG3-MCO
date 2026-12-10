package com.anny.service;

import com.anny.data.Database;
import com.anny.data.DatabaseStorage;
import com.anny.model.*;
import com.anny.sql.AnnotatedFlowchartRepository;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AnnotatedFlowchartController {

    private static final String NO_PLAN =
            "You do not have a plan yet. Create one first.";

    private final Database db;
    private final DatabaseStorage storage;
    private final AnnotatedFlowchartRepository planRepository;

    public AnnotatedFlowchartController(Database db, DatabaseStorage storage) {
        this.db = db;
        this.storage = storage;
        this.planRepository = new AnnotatedFlowchartRepository();
    }

    public AnnotatedFlowchartModel getPlanFor(StudentModel student) {
        if (student == null) return null;
        return db.findPlanByStudent(student.getStudentID());
    }

    public CourseModel getCourse(String courseCode) {
        return db.findCourse(courseCode);
    }

    public List<TransactionModel> getTransactionsFor(StudentModel student) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) return new ArrayList<>();
        return db.getTransactionsForPlan(plan.getAnnotatedFlowchartID());
    }

    public String createPlan(StudentModel student) {
        if (student == null) return "Please log in first.";
        if (getPlanFor(student) != null) return "You already have a plan.";

        FlowchartModel flowchart =
                db.findFlowchartByProgram(student.getProgram().getProgramID());

        if (flowchart == null) {
            return "No official flowchart was found for your program.";
        }

        try {
            AnnotatedFlowchartModel plan = new AnnotatedFlowchartModel(
                    db.nextPlanID(), student, flowchart,
                    student.getStudentName() + "'s plan");

            for (FlowchartCourseModel fc : flowchart.getDefaultCourses()) {
                boolean inThePast = isBefore(
                        fc.getDefaultYear(), fc.getDefaultTerm(),
                        student.getStudentYear(), student.getStudentTerm());

                CourseStatus status = inThePast
                        ? CourseStatus.COMPLETED : CourseStatus.PLANNED;

                plan.addCourse(new RegularAnnotatedCourse(
                        db.nextAnnotatedCourseID(), fc.getCourse(),
                        fc.getDefaultYear(), fc.getDefaultTerm(), status));
            }

            plan.markSaved();
            db.addPlan(plan);

            recordPlanUpdate(student, plan, "Plan Created",
                    "No plan", plan.getAnnotatedName());

            return null;

        } catch (IllegalArgumentException e) {
            return "Could not create the plan: " + e.getMessage();
        }
    }

    public String moveCourse(
            StudentModel student, String courseCode, int year, int term) {

        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) return NO_PLAN;

        AnnotatedCourseModel course = plan.findCourse(courseCode);
        if (course == null) return courseCode + " is not in your plan.";

        int previousYear = course.getYear();
        int previousTerm = course.getTerm();
        int unitsBefore = plan.getCountedUnits();

        try {
            String result = plan.moveCourse(course, year, term);

            if (result == null
                    && (previousYear != course.getYear()
                    || previousTerm != course.getTerm())) {

                db.addTransaction(new CourseMovementTransaction(
                        db.nextTransactionID(), student,
                        plan.getAnnotatedFlowchartID(), LocalDateTime.now(),
                        course.getCourse(), previousYear, previousTerm,
                        course.getYear(), course.getTerm(), unitsBefore,
                        plan.getCountedUnits()));
            }

            return result;

        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    public String addCourse(
            StudentModel student, String courseCode,
            int year, int term, CourseStatus status) {

        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) return NO_PLAN;

        CourseModel course = db.findCourse(courseCode);
        if (course == null) return "Course not found.";

        if (!plan.getBaseFlowchart().containsCourse(course.getCourseCode())) {
            return course.getCourseCode()
                    + " is not on your program's flowchart.";
        }

        int unitsBefore = plan.getCountedUnits();

        try {
            plan.addCourse(new RegularAnnotatedCourse(
                    db.nextAnnotatedCourseID(), course, year, term, status));

            db.addTransaction(new CourseAdditionTransaction(
                    db.nextTransactionID(), student,
                    plan.getAnnotatedFlowchartID(), LocalDateTime.now(),
                    course, year, term, unitsBefore, plan.getCountedUnits()));

            return null;

        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    public String addCustomCourse(
            StudentModel student, String courseCode, String courseTitle,
            int academicUnits, int year, int term, CourseStatus status) {

        if (student == null) return "Student cannot be null.";
        if (courseCode == null || courseCode.isBlank()) {
            return "Course code cannot be empty.";
        }
        if (courseTitle == null || courseTitle.isBlank()) {
            return "Course title cannot be empty.";
        }
        if (academicUnits < 0) return "Academic units cannot be negative.";
        if (year < 1 || term < 1 || term > 3) {
            return "Invalid year or term.";
        }
        if (status == null) return "Course status cannot be empty.";

        String code = courseCode.trim().toUpperCase();
        String title = courseTitle.trim();

        if (db.findCourse(code) != null) {
            return code + " already exists in the course directory.";
        }

        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) return "No flowchart plan was found.";
        if (plan.findCourse(code) != null) {
            return code + " is already in your plan.";
        }

        try {
            CustomCourseModel customCourse = new CustomCourseModel(
                    db.nextCustomCourseID(), code, title, academicUnits);

            RegularAnnotatedCourse annotatedCourse =
                    new RegularAnnotatedCourse(
                            db.nextAnnotatedCourseID(), customCourse,
                            year, term, status);

            int unitsBefore = plan.getCountedUnits();

            plan.addCourse(annotatedCourse);
            db.registerCustomCourse(customCourse);

            db.addTransaction(new CourseAdditionTransaction(
                    db.nextTransactionID(), student,
                    plan.getAnnotatedFlowchartID(), LocalDateTime.now(),
                    customCourse, year, term,
                    unitsBefore, plan.getCountedUnits()));

            return null;

        } catch (IllegalArgumentException | IllegalStateException e) {
            return e.getMessage();
        }
    }

    public String addFlexibleCourse(
            StudentModel student, String slotCode, String courseCode,
            int year, int term, CourseStatus status) {

        try {
            AnnotatedFlowchartModel plan = getPlanFor(student);
            if (plan == null) return NO_PLAN;

            FlexibleCourseSlotModel slot = plan.findFlexibleSlot(slotCode);

            if (slot == null) {
                throw new IllegalArgumentException("Flexible GE slot not found.");
            }

            CourseModel selectedCourse = null;

            for (CourseModel eligibleCourse : slot.getEligibleCourses()) {
                if (eligibleCourse.getCourseCode().equalsIgnoreCase(courseCode)) {
                    selectedCourse = eligibleCourse;
                    break;
                }
            }

            if (selectedCourse == null) {
                throw new IllegalArgumentException(
                        "This course is not eligible for the selected slot.");
            }

            AnnotatedCourseModel current =
                    plan.findCourseForFlexibleSlot(slotCode);

            if (current != null
                    && current.getCourse().getCourseCode()
                    .equalsIgnoreCase(courseCode)) {
                return null;
            }

            int unitsBefore = plan.getCountedUnits();

            int assignedYear = current == null ? year : current.getYear();
            int assignedTerm = current == null ? term : current.getTerm();
            CourseStatus assignedStatus =
                    current == null ? status : current.getStatus();

            if (current != null) {
                int unitsAfterRemoval =
                        unitsBefore - current.getCountedUnits();

                db.addTransaction(new CourseRemovalTransaction(
                        db.nextTransactionID(), student,
                        plan.getAnnotatedFlowchartID(), LocalDateTime.now(),
                        current.getCourse(), current.getYear(),
                        current.getTerm(), unitsBefore, unitsAfterRemoval));
            }

            RegularAnnotatedCourse replacement = new RegularAnnotatedCourse(
                    db.nextAnnotatedCourseID(), selectedCourse,
                    assignedYear, assignedTerm, assignedStatus, slotCode);

            plan.assignCourseToFlexibleSlot(replacement);

            int unitsAfter = plan.getCountedUnits();

            db.addTransaction(new CourseAdditionTransaction(
                    db.nextTransactionID(), student,
                    plan.getAnnotatedFlowchartID(), LocalDateTime.now(),
                    selectedCourse, assignedYear, assignedTerm,
                    current == null ? unitsBefore
                            : unitsBefore - current.getCountedUnits(),
                    unitsAfter));

            return null;

        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    public String creditCourse(
            StudentModel student, String courseCode, String creditedFrom) {

        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) return NO_PLAN;

        AnnotatedCourseModel existing = plan.findCourse(courseCode);
        if (existing == null) return courseCode + " is not in your plan.";

        int previousYear = existing.getYear();
        int previousTerm = existing.getTerm();
        int unitsBefore = plan.getCountedUnits();

        try {
            CreditedAnnotatedCourse credited = new CreditedAnnotatedCourse(
                    db.nextAnnotatedCourseID(), existing.getCourse(),
                    previousYear, previousTerm, creditedFrom);

            plan.removeCourse(existing);
            plan.addCourse(credited);

            db.addTransaction(new CourseCreditTransaction(
                    db.nextTransactionID(), student,
                    plan.getAnnotatedFlowchartID(), LocalDateTime.now(),
                    existing.getCourse(), previousYear, previousTerm,
                    creditedFrom, unitsBefore, plan.getCountedUnits()));

            return null;

        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    public String removeCourse(StudentModel student, String courseCode) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) return NO_PLAN;

        AnnotatedCourseModel course = plan.findCourse(courseCode);
        if (course == null) return courseCode + " is not in your plan.";

        int previousYear = course.getYear();
        int previousTerm = course.getTerm();
        int unitsBefore = plan.getCountedUnits();

        if (plan.removeCourse(course)) {
            db.addTransaction(new CourseRemovalTransaction(
                    db.nextTransactionID(), student,
                    plan.getAnnotatedFlowchartID(), LocalDateTime.now(),
                    course.getCourse(), previousYear, previousTerm,
                    unitsBefore, plan.getCountedUnits()));
        }

        return null;
    }

    public String setCourseStatus(
            StudentModel student, String courseCode, CourseStatus status) {

        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) return NO_PLAN;

        AnnotatedCourseModel course = plan.findCourse(courseCode);
        if (course == null) return courseCode + " is not in your plan.";

        CourseStatus previousStatus = course.getStatus();
        int year = course.getYear();
        int term = course.getTerm();
        int unitsBefore = plan.getCountedUnits();

        try {
            plan.setCourseStatus(course, status);

            if (previousStatus != course.getStatus()) {
                db.addTransaction(new CourseStatusTransaction(
                        db.nextTransactionID(), student,
                        plan.getAnnotatedFlowchartID(), LocalDateTime.now(),
                        course.getCourse(), previousStatus, course.getStatus(),
                        year, term, unitsBefore, plan.getCountedUnits()));
            }

            return null;

        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    public String setTermCourseStatuses(
            StudentModel student, int year, int term, CourseStatus status) {

        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) return NO_PLAN;

        List<AnnotatedCourseModel> affectedCourses =
                new ArrayList<>(plan.getCoursesForTerm(year, term));

        List<CourseStatus> previousStatuses = new ArrayList<>();

        for (AnnotatedCourseModel course : affectedCourses) {
            previousStatuses.add(course.getStatus());
        }

        int unitsBefore = plan.getCountedUnits();

        try {
            plan.setCourseStatuses(affectedCourses, status);

            for (int i = 0; i < affectedCourses.size(); i++) {
                AnnotatedCourseModel course = affectedCourses.get(i);
                CourseStatus previousStatus = previousStatuses.get(i);

                if (previousStatus != course.getStatus()) {
                    db.addTransaction(new CourseStatusTransaction(
                            db.nextTransactionID(), student,
                            plan.getAnnotatedFlowchartID(), LocalDateTime.now(),
                            course.getCourse(), previousStatus, course.getStatus(),
                            year, term, unitsBefore, plan.getCountedUnits()));
                }
            }

            return null;

        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    public boolean undo(StudentModel student) {
        AnnotatedFlowchartModel plan = getPlanFor(student);

        if (plan == null || !plan.undo()) return false;

        recordPlanUpdate(student, plan, "Undo",
                "Current plan state", "Previous plan state");

        return true;
    }

    public boolean redo(StudentModel student) {
        AnnotatedFlowchartModel plan = getPlanFor(student);

        if (plan == null || !plan.redo()) return false;

        recordPlanUpdate(student, plan, "Redo",
                "Previous plan state", "Restored plan state");

        return true;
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
        if (plan == null) return NO_PLAN;

        int previousExtraYears = plan.getAnnotatedExtraYears();

        try {
            plan.setAnnotatedExtraYears(extraYears);

            if (previousExtraYears != plan.getAnnotatedExtraYears()) {
                recordPlanUpdate(student, plan, "Extra Years",
                        String.valueOf(previousExtraYears),
                        String.valueOf(plan.getAnnotatedExtraYears()));
            }

            return null;

        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    public String renamePlan(StudentModel student, String newName) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) return NO_PLAN;

        String previousName = plan.getAnnotatedName();

        try {
            plan.setAnnotatedName(newName);

            if (!previousName.equals(plan.getAnnotatedName())) {
                recordPlanUpdate(student, plan, "Plan Name",
                        previousName, plan.getAnnotatedName());
            }

            return null;

        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    public List<String> getProblems(StudentModel student) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) return new ArrayList<>();
        return plan.getAllProblems();
    }

    public String saveDraft(StudentModel student) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) return NO_PLAN;

        plan.markSaved();
        return savePlanToSQL(plan);
    }

    public String saveFinal(StudentModel student) {
        AnnotatedFlowchartModel plan = getPlanFor(student);
        if (plan == null) return NO_PLAN;

        List<String> problems = plan.getAllProblems();

        if (!problems.isEmpty()) {
            return "Fix these before saving the final plan:\n- "
                    + String.join("\n- ", problems);
        }

        plan.markSaved();
        return savePlanToSQL(plan);
    }

    private String savePlanToSQL(AnnotatedFlowchartModel plan) {
        try {
            planRepository.savePlan(plan);
            return null;
        } catch (SQLException e) {
            e.printStackTrace();
            return "Could not save your plan to the database: " + e.getMessage();
        }
    }

    private static boolean isBefore(int y1, int t1, int y2, int t2) {
        return y1 < y2 || (y1 == y2 && t1 < t2);
    }

    private void recordPlanUpdate(
            StudentModel student, AnnotatedFlowchartModel plan,
            String updateType, String previousValue, String newValue) {

        db.addTransaction(new PlanUpdateTransaction(
                db.nextTransactionID(), student,
                plan.getAnnotatedFlowchartID(), LocalDateTime.now(),
                updateType, previousValue, newValue));
    }
}
