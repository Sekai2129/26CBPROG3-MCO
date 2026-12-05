package com.anny.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CourseModel implements UnitBearing {

    private final int courseID;
    private final String courseCode;
    private final String courseTitle;
    private final int courseUnits;
    private final int nonAcademicUnits;

    private final ArrayList<CourseRequisiteModel> requisites =
            new ArrayList<>();

    // Keeps compatibility with existing four-argument constructor calls.
    public CourseModel(int courseID, String courseCode,
                       String courseTitle, int courseUnits) {
        this(courseID, courseCode, courseTitle, courseUnits, 0);
    }

    public CourseModel(int courseID, String courseCode,
                       String courseTitle, int courseUnits,
                       int nonAcademicUnits) {

        if (courseID < 1) {
            throw new IllegalArgumentException("Course ID must be positive.");
        }

        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Course code cannot be empty.");
        }

        if (courseTitle == null || courseTitle.isBlank()) {
            throw new IllegalArgumentException("Course title cannot be empty.");
        }

        if (courseUnits < 0 || nonAcademicUnits < 0) {
            throw new IllegalArgumentException("Units cannot be negative.");
        }

        this.courseID = courseID;
        this.courseCode = courseCode.trim();
        this.courseTitle = courseTitle.trim();
        this.courseUnits = courseUnits;
        this.nonAcademicUnits = nonAcademicUnits;
    }

    public int getCourseID() {
        return courseID;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public int getCourseUnits() {
        return courseUnits;
    }

    public int getNonAcademicUnits() {
        return nonAcademicUnits;
    }

    public void addRequisite(CourseRequisiteModel requisite) {
        if (requisite == null) {
            throw new IllegalArgumentException("Requisite cannot be null.");
        }

        requisites.add(requisite);
    }

    public List<CourseRequisiteModel> getRequisites() {
        return Collections.unmodifiableList(requisites);
    }

    @Override
    public int getCountedUnits() {
        return courseUnits;
    }
}
