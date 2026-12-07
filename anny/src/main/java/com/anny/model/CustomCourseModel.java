package com.anny.model;

/**
 * Represents a course manually added by the student.
 *
 * Custom courses use the existing CourseModel structure so they can
 * work with the current annotated-course and transaction classes.
 * They do not contain official prerequisite information.
 */
public class CustomCourseModel extends CourseModel {

    public CustomCourseModel(
            int courseID,
            String courseCode,
            String courseTitle,
            int courseUnits
    ) {
        super(courseID, courseCode, courseTitle, courseUnits, 0);
    }

    public boolean isCustomCourse() {
        return true;
    }
}
