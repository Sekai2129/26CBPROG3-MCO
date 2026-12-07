package com.anny.model;

import java.time.LocalDateTime;

/** Records a course being removed from a student's annotated plan. */
public class CourseRemovalTransaction extends CourseTransaction {

    private final int previousYear;
    private final int previousTerm;
    private final int unitsBefore;
    private final int unitsAfter;

    public CourseRemovalTransaction(int transactionID, StudentModel actor,
                                    int annotatedFlowchartID,
                                    LocalDateTime transactionDateTime,
                                    CourseModel course, int previousYear,
                                    int previousTerm, int unitsBefore,
                                    int unitsAfter) {
        super(transactionID, actor, annotatedFlowchartID,
                transactionDateTime, course);
        if (previousYear < 1 || previousTerm < 1) {
            throw new IllegalArgumentException("Previous year and term must be positive.");
        }
        if (unitsBefore < 0 || unitsAfter < 0) {
            throw new IllegalArgumentException("Unit totals cannot be negative.");
        }

        this.previousYear = previousYear;
        this.previousTerm = previousTerm;
        this.unitsBefore = unitsBefore;
        this.unitsAfter = unitsAfter;
    }

    public int getPreviousYear() { return previousYear; }
    public int getPreviousTerm() { return previousTerm; }
    public int getUnitsBefore() { return unitsBefore; }
    public int getUnitsAfter() { return unitsAfter; }

    @Override
    public String getTransactionType() { return "Course Removal"; }

    @Override
    public String getDescription() {
        return "Removed " + getCourse().getCourseCode()
                + " from Year " + previousYear + ", Term " + previousTerm + ".";
    }

    @Override
    public int getUnitImpact() { return unitsAfter - unitsBefore; }
}
