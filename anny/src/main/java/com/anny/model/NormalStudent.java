package com.anny.model;

/** A regular student who follows the flowchart as it is. */
public class NormalStudent extends StudentModel {

    private String blockSection;     // attribute that only NormalStudent has

    public NormalStudent(int studentID, ProgramModel program, String studentName,
                         String studentEmail, String studentPassword,
                         int studentYear, int studentTerm, String blockSection) {
        super(studentID, program, studentName, studentEmail, studentPassword,
                studentYear, studentTerm);
        this.blockSection = blockSection;
    }

    public String getBlockSection() {
        return blockSection;
    }

    public void setBlockSection(String blockSection) {
        this.blockSection = blockSection;
    }

    @Override
    public String getStudentTypeLabel() {
        return "Normal";
    }

    @Override
    public int getMaxUnitsPerTerm() {
        return getBaseMaxUnits();
    }
}
