package com.anny.model;

/** A student who shifted into this program from another one. */
public class ShifteeStudent extends StudentModel {

    private final ProgramModel previousProgram;

    public ShifteeStudent(
            int studentId,
            ProgramModel program,
            String studentName,
            String studentEmail,
            String studentPassword,
            int studentYear,
            int studentTerm,
            ProgramModel previousProgram
    ) {
        this(studentId, program, studentName, studentEmail,
                studentPassword, studentYear, studentTerm,
                previousProgram, false);
    }

    public ShifteeStudent(
            int studentId,
            ProgramModel program,
            String studentName,
            String studentEmail,
            String password,
            int studentYear,
            int studentTerm,
            ProgramModel previousProgram,
            boolean isPasswordHash
    ) {
        super(studentId, program, studentName, studentEmail,
                password, studentYear, studentTerm, isPasswordHash);

        this.previousProgram = previousProgram;
    }

    public ProgramModel getPreviousProgram() {
        return previousProgram;
    }

    @Override
    public String getStudentTypeLabel() {
        if (previousProgram == null) {
            return "Shiftee";
        }

        return "Shiftee from " + previousProgram.getProgramCode();
    }

    @Override
    public int getMaxUnitsPerTerm() {
        return getBaseMaxUnits();
    }
}