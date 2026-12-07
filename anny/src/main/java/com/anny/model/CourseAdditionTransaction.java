package com.anny.model;

import java.time.LocalDateTime;

/** Records a course being added to a student's annotated plan. */
public class CourseAdditionTransaction extends CourseTransaction {

    private final int year;
    private final int term;
    private final int unitsBefore;
    private final int unitsAfter;

    public CourseAdditionTransaction(int transactionID, StudentModel actor,
                                     int annotatedFlowchartID,
                                     LocalDateTime transactionDateTime,
                                     CourseModel course, int year, int term,
                                     int unitsBefore, int unitsAfter) {
        super(transactionID, actor, annotatedFlowchartID,
                transactionDateTime, course);
        validatePlacement(year, term);
        validateUnits(unitsBefore, unitsAfter);

        this.year = year;
        this.term = term;
        this.unitsBefore = unitsBefore;
        this.unitsAfter = unitsAfter;
    }

    private static void validatePlacement(int year, int term) {
        if (year < 1 || term < 1) {
            throw new IllegalArgumentException("Year and term must be positive.");
        }
    }

    private static void validateUnits(int before, int after) {
        if (before < 0 || after < 0) {
            throw new IllegalArgumentException("Unit totals cannot be negative.");
        }
    }

    public int getYear() { return year; }
    public int getTerm() { return term; }
    public int getUnitsBefore() { return unitsBefore; }
    public int getUnitsAfter() { return unitsAfter; }

    @Override
    public String getTransactionType() { return "Course Addition"; }

    @Override
    public String getDescription() {
        return "Added " + getCourse().getCourseCode()
                + " to Year " + year + ", Term " + term + ".";
    }

    @Override
    public int getUnitImpact() { return unitsAfter - unitsBefore; }
}
