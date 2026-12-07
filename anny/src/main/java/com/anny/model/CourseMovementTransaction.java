package com.anny.model;

import java.time.LocalDateTime;

/** Records a course being moved between academic years or terms. */
public class CourseMovementTransaction extends CourseTransaction {

    private final int previousYear;
    private final int previousTerm;
    private final int newYear;
    private final int newTerm;
    private final int unitsBefore;
    private final int unitsAfter;

    public CourseMovementTransaction(int transactionID, StudentModel actor,
                                     int annotatedFlowchartID,
                                     LocalDateTime transactionDateTime,
                                     CourseModel course,
                                     int previousYear, int previousTerm,
                                     int newYear, int newTerm,
                                     int unitsBefore, int unitsAfter) {
        super(transactionID, actor, annotatedFlowchartID,
                transactionDateTime, course);
        if (previousYear < 1 || previousTerm < 1 || newYear < 1 || newTerm < 1) {
            throw new IllegalArgumentException("All year and term values must be positive.");
        }
        if (unitsBefore < 0 || unitsAfter < 0) {
            throw new IllegalArgumentException("Unit totals cannot be negative.");
        }

        this.previousYear = previousYear;
        this.previousTerm = previousTerm;
        this.newYear = newYear;
        this.newTerm = newTerm;
        this.unitsBefore = unitsBefore;
        this.unitsAfter = unitsAfter;
    }

    public int getPreviousYear() { return previousYear; }
    public int getPreviousTerm() { return previousTerm; }
    public int getNewYear() { return newYear; }
    public int getNewTerm() { return newTerm; }
    public int getUnitsBefore() { return unitsBefore; }
    public int getUnitsAfter() { return unitsAfter; }

    @Override
    public String getTransactionType() { return "Course Movement"; }

    @Override
    public String getDescription() {
        return "Moved " + getCourse().getCourseCode() + " from Year "
                + previousYear + ", Term " + previousTerm + " to Year "
                + newYear + ", Term " + newTerm + ".";
    }

    @Override
    public int getUnitImpact() { return unitsAfter - unitsBefore; }
}
