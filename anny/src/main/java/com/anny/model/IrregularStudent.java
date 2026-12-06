package com.anny.model;

public class IrregularStudent extends StudentModel {

    // Attribute that only IrregularStudent has.
    private int unitOverloadAllowance;

    public IrregularStudent(int studentId, ProgramModel program, String studentName,
                            String studentEmail, String studentPassword,
                            int studentYear, int studentTerm, int unitOverloadAllowance) {
        super(studentId, program, studentName, studentEmail, studentPassword,
                studentYear, studentTerm);
        setUnitOverloadAllowance(unitOverloadAllowance);
    }

    public int getUnitOverloadAllowance() {
        return unitOverloadAllowance;
    }

    public void setUnitOverloadAllowance(int unitOverloadAllowance) {
        if (unitOverloadAllowance < 0) {
            throw new IllegalArgumentException("Overload allowance cannot be negative.");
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
