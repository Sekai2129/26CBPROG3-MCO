package com.anny.model;

/** A regular student who follows the flowchart as it is. */
public class NormalStudent extends StudentModel {

    private String blockSection;

    public NormalStudent(
            int studentID,
            ProgramModel program,
            String studentName,
            String studentEmail,
            String studentPassword,
            int studentYear,
            int studentTerm,
            String blockSection
    ) {
        this(studentID, program, studentName, studentEmail,
                studentPassword, studentYear, studentTerm,
                blockSection, false);
    }

    public NormalStudent(
            int studentID,
            ProgramModel program,
            String studentName,
            String studentEmail,
            String password,
            int studentYear,
            int studentTerm,
            String blockSection,
            boolean isPasswordHash
    ) {
        super(studentID, program, studentName, studentEmail,
                password, studentYear, studentTerm, isPasswordHash);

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