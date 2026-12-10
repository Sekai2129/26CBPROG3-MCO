package com.anny.model;

public class IrregularStudent extends StudentModel {

    private int unitOverloadAllowance;

    public IrregularStudent(
            int studentId,
            ProgramModel program,
            String studentName,
            String studentEmail,
            String studentPassword,
            int studentYear,
            int studentTerm,
            int unitOverloadAllowance
    ) {
        this(studentId, program, studentName, studentEmail,
                studentPassword, studentYear, studentTerm,
                unitOverloadAllowance, false);
    }

    public IrregularStudent(
            int studentId,
            ProgramModel program,
            String studentName,
            String studentEmail,
            String password,
            int studentYear,
            int studentTerm,
            int unitOverloadAllowance,
            boolean isPasswordHash
    ) {
        super(studentId, program, studentName, studentEmail,
                password, studentYear, studentTerm, isPasswordHash);

        setUnitOverloadAllowance(unitOverloadAllowance);
    }

    public int getUnitOverloadAllowance() {
        return unitOverloadAllowance;
    }

    public void setUnitOverloadAllowance(int unitOverloadAllowance) {
        if (unitOverloadAllowance < 0) {
            throw new IllegalArgumentException(
                    "Overload allowance cannot be negative."
            );
        }

        this.unitOverloadAllowance = unitOverloadAllowance;
    }

    @Override
    public String getStudentTypeLabel() {
        return "Irregular";
    }

    @Override
    public int getMaxUnitsPerTerm() {
        return getBaseMaxUnits() + unitOverloadAllowance;
    }
}