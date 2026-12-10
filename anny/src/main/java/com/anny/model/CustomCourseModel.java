package com.anny.model;

/**
 * Represents a course manually added by the student.
 */
public class CustomCourseModel extends CourseModel {

    // Keeps compatibility with existing four-argument constructor calls.
    public CustomCourseModel(
            int courseID,
            String courseCode,
            String courseTitle,
            int courseUnits
    ) {
        this(courseID, courseCode, courseTitle, courseUnits, 0);
    }

    public CustomCourseModel(
            int courseID,
            String courseCode,
            String courseTitle,
            int courseUnits,
            int nonAcademicUnits
    ) {
        super(courseID, courseCode, courseTitle,
                courseUnits, nonAcademicUnits);
    }

    public boolean isCustomCourse() {
        return true;
    }
}