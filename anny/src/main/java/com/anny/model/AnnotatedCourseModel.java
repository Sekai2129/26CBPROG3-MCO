
package com.anny.model;

/**
 * Abstract parent of every course placed in a student's plan.
 * One row of the ANNOTATED_COURSE table.
 */
public abstract class AnnotatedCourseModel implements UnitBearing, Displayable {

    private final int annotatedCourseID;
    private final CourseModel course;
    private int year;
    private int term;
    private CourseStatus status;

    // Null when this course does not fulfill a flexible curriculum slot.
    private final String flexibleSlotCode;

    protected AnnotatedCourseModel(int annotatedCourseID, CourseModel course,
                                   int year, int term, CourseStatus status) {
        this(annotatedCourseID, course, year, term, status, null);
    }

    protected AnnotatedCourseModel(int annotatedCourseID, CourseModel course,
                                   int year, int term, CourseStatus status,
                                   String flexibleSlotCode) {

        if (course == null) {
            throw new IllegalArgumentException("A placed course needs a course.");
        }

        if (annotatedCourseID < 1) {
            throw new IllegalArgumentException(
                    "Annotated course ID must be positive.");
        }

        if (flexibleSlotCode != null && flexibleSlotCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Flexible slot code cannot be blank.");
        }

        this.annotatedCourseID = annotatedCourseID;
        this.course = course;
        this.flexibleSlotCode = flexibleSlotCode;

        moveTo(year, term);
        setStatus(status);
    }

    public int getAnnotatedCourseID() {
        return annotatedCourseID;
    }

    public CourseModel getCourse() {
        return course;
    }

    public int getYear() {
        return year;
    }

    public int getTerm() {
        return term;
    }

    public CourseStatus getStatus() {
        return status;
    }

    public String getFlexibleSlotCode() {
        return flexibleSlotCode;
    }

    public boolean fulfillsFlexibleSlot() {
        return flexibleSlotCode != null;
    }

    public final void moveTo(int year, int term) {
        if (year < 1 || term < 1) {
            throw new IllegalArgumentException(
                    "Year and term must be 1 or higher.");
        }

        this.year = year;
        this.term = term;
    }

    public final void setStatus(CourseStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be empty.");
        }

        this.status = status;
    }

    public abstract String getTypeLabel();

    @Override
    public String getText() {
        return course.getCourseCode() + " (" + getTypeLabel()
                + ") Y" + year + " T" + term;
    }
}
