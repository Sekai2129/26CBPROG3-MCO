package com.anny.model;

/**
 * One requirement: "course X needs requiredCourse Y, of type T".
 * It is one row of the COURSE_REQUISITE table. School data, so read-only.
 */

public class CourseRequisiteModel {

    private final CourseModel course;            // the course that has the requirement
    private final CourseModel requiredCourse;    // the course it needs
    private final RequisiteType requisiteType;   // HARD, SOFT or CO

    public CourseRequisiteModel(CourseModel course, CourseModel requiredCourse,
                                RequisiteType requisiteType) {
        if (course == null || requiredCourse == null || requisiteType == null) {
            throw new IllegalArgumentException("Course, required course and type are all needed.");
        }
        if (course == requiredCourse) {
            throw new IllegalArgumentException("A course cannot require itself.");
        }
        this.course = course;
        this.requiredCourse = requiredCourse;
        this.requisiteType = requisiteType;
    }

    public CourseModel getCourse() {
        return course;
    }

    public CourseModel getRequiredCourse() {
        return requiredCourse;
    }

    public RequisiteType getRequisiteType() {
        return requisiteType;
    }

}