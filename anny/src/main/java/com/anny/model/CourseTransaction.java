package com.anny.model;

import java.time.LocalDateTime;

/** Abstract parent for transactions that affect a specific course in a plan. */
public abstract class CourseTransaction extends TransactionModel {

    private final CourseModel course;

    protected CourseTransaction(int transactionID, StudentModel actor,
                                 int annotatedFlowchartID,
                                 LocalDateTime transactionDateTime,
                                 CourseModel course) {
        super(transactionID, actor, annotatedFlowchartID, transactionDateTime);

        if (course == null) {
            throw new IllegalArgumentException("A course transaction needs a course.");
        }

        this.course = course;
    }

    public CourseModel getCourse() {
        return course;
    }
}
