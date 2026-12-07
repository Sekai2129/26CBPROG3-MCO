package com.anny.model;

import java.time.LocalDateTime;

/**
 * Abstract record of an action performed by a student on an annotated plan.
 * Concrete transaction classes provide their own description and unit impact.
 */
public abstract class TransactionModel {

    private final int transactionID;
    private final StudentModel actor;
    private final int annotatedFlowchartID;
    private final LocalDateTime transactionDateTime;

    protected TransactionModel(int transactionID, StudentModel actor,
                               int annotatedFlowchartID,
                               LocalDateTime transactionDateTime) {
        if (transactionID < 1) {
            throw new IllegalArgumentException("Transaction ID must be positive.");
        }
        if (actor == null) {
            throw new IllegalArgumentException("A transaction needs an actor.");
        }
        if (annotatedFlowchartID < 1) {
            throw new IllegalArgumentException("Plan ID must be positive.");
        }
        if (transactionDateTime == null) {
            throw new IllegalArgumentException("Transaction date and time are required.");
        }

        this.transactionID = transactionID;
        this.actor = actor;
        this.annotatedFlowchartID = annotatedFlowchartID;
        this.transactionDateTime = transactionDateTime;
    }

    public int getTransactionID() {
        return transactionID;
    }

    public StudentModel getActor() {
        return actor;
    }

    public int getAnnotatedFlowchartID() {
        return annotatedFlowchartID;
    }

    public LocalDateTime getTransactionDateTime() {
        return transactionDateTime;
    }

    public abstract String getTransactionType();

    public abstract String getDescription();

    /** Difference between the plan's unit total after and before this action. */
    public abstract int getUnitImpact();
}
