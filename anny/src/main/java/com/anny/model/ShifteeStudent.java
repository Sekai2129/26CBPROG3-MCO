package com.anny.model;

/** A student who shifted into this program from another one. */
public class ShifteeStudent extends StudentModel {

    private final ProgramModel previousProgram;   // attribute that only ShifteeStudent has

    public ShifteeStudent(int studentId, ProgramModel program, String studentName,
                          String studentEmail, String studentPassword,
                          int studentYear, int studentTerm, ProgramModel previousProgram) {
        super(studentId, program, studentName, studentEmail, studentPassword,
                studentYear, studentTerm);
        if (previousProgram == null) {
            throw new IllegalArgumentException("A shiftee needs a previous program.");
        }
        this.previousProgram = previousProgram;
    }

    public ProgramModel getPreviousProgram() {
        return previousProgram;
    }

    @Override
    public String getStudentTypeLabel() {
        return "Shiftee from " + previousProgram.getProgramCode();
    }

    @Override
    public int getMaxUnitsPerTerm() {
        return getBaseMaxUnits();
    }
}
