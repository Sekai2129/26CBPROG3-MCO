package com.anny.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A flexible curriculum requirement that can be fulfilled
 * by selecting one of its eligible courses.
 */
public class FlexibleCourseSlotModel {

    private final String slotCode;
    private final String slotTitle;
    private final int defaultYear;
    private final int defaultTerm;

    private final ArrayList<CourseModel> eligibleCourses =
            new ArrayList<>();

    public FlexibleCourseSlotModel(String slotCode, String slotTitle,
                                   int defaultYear, int defaultTerm) {

        if (slotCode == null || slotCode.isBlank()) {
            throw new IllegalArgumentException("Slot code cannot be empty.");
        }

        if (slotTitle == null || slotTitle.isBlank()) {
            throw new IllegalArgumentException("Slot title cannot be empty.");
        }

        if (defaultYear < 1 || defaultTerm < 1) {
            throw new IllegalArgumentException(
                    "Year and term must be 1 or higher.");
        }

        this.slotCode = slotCode.trim();
        this.slotTitle = slotTitle.trim();
        this.defaultYear = defaultYear;
        this.defaultTerm = defaultTerm;
    }

    public String getSlotCode() {
        return slotCode;
    }

    public String getSlotTitle() {
        return slotTitle;
    }

    public int getDefaultYear() {
        return defaultYear;
    }

    public int getDefaultTerm() {
        return defaultTerm;
    }

    public List<CourseModel> getEligibleCourses() {
        return Collections.unmodifiableList(eligibleCourses);
    }

    public void addEligibleCourse(CourseModel course) {

        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }

        for (CourseModel existing : eligibleCourses) {
            if (existing.getCourseID() == course.getCourseID()) {
                throw new IllegalArgumentException(
                        "Course is already an eligible option.");
            }
        }

        eligibleCourses.add(course);
    }

    public boolean isEligible(CourseModel course) {

        if (course == null) {
            return false;
        }

        for (CourseModel eligible : eligibleCourses) {
            if (eligible.getCourseID() == course.getCourseID()) {
                return true;
            }
        }

        return false;
    }
}
