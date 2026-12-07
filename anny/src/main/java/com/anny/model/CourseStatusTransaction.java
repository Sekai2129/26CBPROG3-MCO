package com.anny.model;

import java.time.LocalDateTime;

/** Records a course status change, such as Planned to Taking or Completed. */
public class CourseStatusTransaction extends CourseTransaction {

    private final CourseStatus previousStatus;
    private final CourseStatus newStatus;
    private final int year;
    private final int term;
    private final int unitsBefore;
    private final int unitsAfter;

    public CourseStatusTransaction(int transactionID, StudentModel actor,
                                   int annotatedFlowchartID,
                                   LocalDateTime transactionDateTime,
                                   CourseModel course,
                                   CourseStatus previousStatus,
                                   CourseStatus newStatus,
                                   int year, int term,
                                   int unitsBefore, int unitsAfter) {
        super(transactionID, actor, annotatedFlowchartID,
                transactionDateTime, course);
        if (previousStatus == null || newStatus == null) {
            throw new IllegalArgumentException("Both course statuses are required.");
        }
        if (year < 1 || term < 1) {
            throw new IllegalArgumentException("Year and term must be positive.");
        }
        if (unitsBefore < 0 || unitsAfter < 0) {
            throw new IllegalArgumentException("Unit totals cannot be negative.");
        }

        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.year = year;
        this.term = term;
        this.unitsBefore = unitsBefore;
        this.unitsAfter = unitsAfter;
    }

    public CourseStatus getPreviousStatus() { return previousStatus; }
    public CourseStatus getNewStatus() { return newStatus; }
    public int getYear() { return year; }
    public int getTerm() { return term; }
    public int getUnitsBefore() { return unitsBefore; }
    public int getUnitsAfter() { return unitsAfter; }

    @Override
    public String getTransactionType() { return "Course Status Change"; }

    @Override
    public String getDescription() {
        return "Changed " + getCourse().getCourseCode() + " from "
                + previousStatus + " to " + newStatus + ".";
    }

    @Override
    public int getUnitImpact() { return unitsAfter - unitsBefore; }
}
