package com.anny.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FlowchartModel {

    private final int flowchartID;
    private final int flowchartCurriculumYear;
    private final int flowchartMinUnits;
    private final int programID;

    private final ArrayList<FlowchartCourseModel> defaultCourses =
            new ArrayList<>();

    private final ArrayList<FlexibleCourseSlotModel> flexibleSlots =
            new ArrayList<>();

    public FlowchartModel(int flowchartID, int programID,
                          int flowchartCurriculumYear, int flowchartMinUnits) {

        if (flowchartID < 1 || programID < 1) {
            throw new IllegalArgumentException("IDs must be 1 or higher.");
        }

        if (flowchartCurriculumYear < 1 || flowchartMinUnits < 0) {
            throw new IllegalArgumentException("Invalid flowchart information.");
        }

        this.flowchartID = flowchartID;
        this.programID = programID;
        this.flowchartCurriculumYear = flowchartCurriculumYear;
        this.flowchartMinUnits = flowchartMinUnits;
    }

    public int getFlowchartID() {
        return flowchartID;
    }

    public int getFlowchartCurriculumYear() {
        return flowchartCurriculumYear;
    }

    public int getFlowchartMinUnits() {
        return flowchartMinUnits;
    }

    public int getProgramID() {
        return programID;
    }

    // Fixed courses

    public List<FlowchartCourseModel> getDefaultCourses() {
        return Collections.unmodifiableList(defaultCourses);
    }

    public void addCourse(CourseModel course, int defaultYear, int defaultTerm) {

        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }

        if (defaultYear < 1 || defaultTerm < 1) {
            throw new IllegalArgumentException(
                    "Year and term must be 1 or higher.");
        }

        if (containsCourse(course.getCourseCode())) {
            throw new IllegalArgumentException(
                    "Course is already in this flowchart.");
        }

        defaultCourses.add(
                new FlowchartCourseModel(course, defaultYear, defaultTerm)
        );
    }

    public ArrayList<FlowchartCourseModel> getCoursesForTerm(int year, int term) {
        ArrayList<FlowchartCourseModel> result = new ArrayList<>();

        for (FlowchartCourseModel fc : defaultCourses) {
            if (fc.getDefaultYear() == year
                    && fc.getDefaultTerm() == term) {
                result.add(fc);
            }
        }

        return result;
    }

    public boolean containsCourse(String courseCode) {

        if (courseCode == null) {
            return false;
        }

        for (FlowchartCourseModel fc : defaultCourses) {
            if (fc.getCourse().getCourseCode()
                    .equalsIgnoreCase(courseCode.trim())) {
                return true;
            }
        }

        return false;
    }

    // Flexible GE requirements

    public List<FlexibleCourseSlotModel> getFlexibleSlots() {
        return Collections.unmodifiableList(flexibleSlots);
    }

    public void addFlexibleSlot(FlexibleCourseSlotModel slot) {

        if (slot == null) {
            throw new IllegalArgumentException("Slot cannot be null.");
        }

        for (FlexibleCourseSlotModel existing : flexibleSlots) {
            if (existing.getSlotCode().equalsIgnoreCase(slot.getSlotCode())) {
                throw new IllegalArgumentException(
                        "This flexible slot already exists.");
            }
        }

        flexibleSlots.add(slot);
    }

    public List<FlexibleCourseSlotModel> getFlexibleSlotsForTerm(
            int year, int term) {

        List<FlexibleCourseSlotModel> result = new ArrayList<>();

        for (FlexibleCourseSlotModel slot : flexibleSlots) {
            if (slot.getDefaultYear() == year
                    && slot.getDefaultTerm() == term) {
                result.add(slot);
            }
        }

        return result;
    }

    // Unit calculation

    public int getTotalUnits() {
        int total = 0;

        for (FlowchartCourseModel fc : defaultCourses) {
            total += fc.getCourse().getCountedUnits();
        }

        for (FlexibleCourseSlotModel slot : flexibleSlots) {
            if (!slot.getEligibleCourses().isEmpty()) {
                total += slot.getEligibleCourses()
                        .get(0)
                        .getCountedUnits();
            }
        }

        return total;
    }
}
