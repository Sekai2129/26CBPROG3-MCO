package com.anny.model;

import java.time.LocalDateTime;

/** Records a course being credited from a previous program or institution. */
public class CourseCreditTransaction extends CourseTransaction {

    private final int previousYear;
    private final int previousTerm;
    private final String creditedFrom;
    private final int unitsBefore;
    private final int unitsAfter;

    public CourseCreditTransaction(int transactionID, StudentModel actor,
                                   int annotatedFlowchartID,
                                   LocalDateTime transactionDateTime,
                                   CourseModel course, int previousYear,
                                   int previousTerm, String creditedFrom,
                                   int unitsBefore, int unitsAfter) {
        super(transactionID, actor, annotatedFlowchartID,
                transactionDateTime, course);
        if (previousYear < 1 || previousTerm < 1) {
            throw new IllegalArgumentException("Previous year and term must be positive.");
        }
        if (creditedFrom == null || creditedFrom.isBlank()) {
            throw new IllegalArgumentException("Credit source cannot be empty.");
        }
        if (unitsBefore < 0 || unitsAfter < 0) {
            throw new IllegalArgumentException("Unit totals cannot be negative.");
        }

        this.previousYear = previousYear;
        this.previousTerm = previousTerm;
        this.creditedFrom = creditedFrom.trim();
        this.unitsBefore = unitsBefore;
        this.unitsAfter = unitsAfter;
    }

    public int getPreviousYear() { return previousYear; }
    public int getPreviousTerm() { return previousTerm; }
    public String getCreditedFrom() { return creditedFrom; }
    public int getUnitsBefore() { return unitsBefore; }
    public int getUnitsAfter() { return unitsAfter; }

    @Override
    public String getTransactionType() { return "Course Credit"; }

    @Override
    public String getDescription() {
        return "Credited " + getCourse().getCourseCode()
                + " from " + creditedFrom + ".";
    }

    @Override
    public int getUnitImpact() { return unitsAfter - unitsBefore; }
}
