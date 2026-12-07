package com.anny.model;

import java.time.LocalDateTime;

/** Records a non-course change to a student's plan, such as renaming it. */
public class PlanUpdateTransaction extends TransactionModel {

    private final String updateType;
    private final String previousValue;
    private final String newValue;

    public PlanUpdateTransaction(int transactionID, StudentModel actor,
                                 int annotatedFlowchartID,
                                 LocalDateTime transactionDateTime,
                                 String updateType, String previousValue,
                                 String newValue) {
        super(transactionID, actor, annotatedFlowchartID, transactionDateTime);
        if (updateType == null || updateType.isBlank()) {
            throw new IllegalArgumentException("Plan update type cannot be empty.");
        }
        if (previousValue == null || newValue == null) {
            throw new IllegalArgumentException("Previous and new values are required.");
        }

        this.updateType = updateType.trim();
        this.previousValue = previousValue;
        this.newValue = newValue;
    }

    public String getUpdateType() { return updateType; }
    public String getPreviousValue() { return previousValue; }
    public String getNewValue() { return newValue; }

    @Override
    public String getTransactionType() { return "Plan Update"; }

    @Override
    public String getDescription() {
        return updateType + " changed from " + previousValue + " to " + newValue + ".";
    }

    @Override
    public int getUnitImpact() { return 0; }
}
