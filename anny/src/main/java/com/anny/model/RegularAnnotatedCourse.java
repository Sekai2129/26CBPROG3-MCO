package com.anny.model;

/** A normal course in the plan. Its units count in full. */
public class RegularAnnotatedCourse extends AnnotatedCourseModel {

    private int retakeCount;

    public RegularAnnotatedCourse(int annotatedCourseID, CourseModel course,
                                  int year, int term, CourseStatus status) {
        this(annotatedCourseID, course, year, term, status, null);
    }

    public RegularAnnotatedCourse(int annotatedCourseID, CourseModel course,
                                  int year, int term, CourseStatus status,
                                  String flexibleSlotCode) {

        super(annotatedCourseID, course, year, term, status,
                flexibleSlotCode);

        this.retakeCount = 0;
    }

    public int getRetakeCount() {
        return retakeCount;
    }

    public void recordRetake() {
        retakeCount++;
    }

    @Override
    public int getCountedUnits() {
        return getCourse().getCountedUnits();
    }

    @Override
    public String getTypeLabel() {
        return "Regular";
    }
}
