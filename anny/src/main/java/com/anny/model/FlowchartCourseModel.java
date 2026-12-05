package com.anny.model;

public class FlowchartCourseModel {

    private final CourseModel course;
    private final int defaultYear;
    private final int defaultTerm;

    public FlowchartCourseModel(CourseModel course, int defaultYear, int defaultTerm) {

        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }

        if (defaultYear < 1 || defaultTerm < 1) {
            throw new IllegalArgumentException(
                    "Year and term must be 1 or higher.");
        }

        this.course = course;
        this.defaultYear = defaultYear;
        this.defaultTerm = defaultTerm;
    }

    public CourseModel getCourse() {
        return course;
    }

    public int getDefaultYear() {
        return defaultYear;
    }

    public int getDefaultTerm() {
        return defaultTerm;
    }
}
