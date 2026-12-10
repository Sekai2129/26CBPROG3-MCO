package com.anny.model;

import com.anny.security.PasswordHasher;

public abstract class StudentModel implements Displayable {

    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int BASE_MAX_UNITS_PER_TERM = 22;

    private final int studentID;
    private final ProgramModel program;

    private String studentName;
    private String studentEmail;
    private String studentPasswordHash;
    private int studentYear;
    private int studentTerm;
    private String universityID = "";

    protected StudentModel(
            int studentID,
            ProgramModel program,
            String studentName,
            String studentEmail,
            String studentPassword,
            int studentYear,
            int studentTerm
    ) {
        this(studentID, program, studentName, studentEmail,
                studentPassword, studentYear, studentTerm, false);
    }

    protected StudentModel(
            int studentID,
            ProgramModel program,
            String studentName,
            String studentEmail,
            String password,
            int studentYear,
            int studentTerm,
            boolean isPasswordHash
    ) {
        if (program == null) {
            throw new IllegalArgumentException(
                    "A student must belong to a program."
            );
        }

        this.studentID = studentID;
        this.program = program;

        setStudentName(studentName);
        setStudentEmail(studentEmail);

        if (isPasswordHash) {
            restorePasswordHash(password);
        } else {
            setStudentPassword(password);
        }

        setStudentYear(studentYear);
        setStudentTerm(studentTerm);
    }

    public int getStudentID() {
        return studentID;
    }

    public ProgramModel getProgram() {
        return program;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        if (studentName == null || studentName.isBlank()) {
            throw new IllegalArgumentException(
                    "Student name cannot be empty."
            );
        }

        this.studentName = studentName.trim();
    }

    public String getStudentEmail() {
        return studentEmail;
    }

    public void setStudentEmail(String studentEmail) {
        if (studentEmail == null || !studentEmail.contains("@")) {
            throw new IllegalArgumentException(
                    "Please enter a valid email address."
            );
        }

        this.studentEmail = studentEmail.trim();
    }

    public int getStudentYear() {
        return studentYear;
    }

    public void setStudentYear(int studentYear) {
        if (studentYear < 1) {
            throw new IllegalArgumentException(
                    "Student year must be at least 1."
            );
        }

        this.studentYear = studentYear;
    }

    public int getStudentTerm() {
        return studentTerm;
    }

    public void setStudentTerm(int studentTerm) {
        if (studentTerm < 1) {
            throw new IllegalArgumentException(
                    "Student term must be at least 1."
            );
        }

        this.studentTerm = studentTerm;
    }

    public String getUniversityID() {
        return universityID;
    }

    public void setUniversityID(String universityID) {
        // Keep your existing university ID validation here.
        this.universityID = universityID;
    }

    public void setStudentPassword(String studentPassword) {
        if (studentPassword == null
                || studentPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be at least "
                    + MIN_PASSWORD_LENGTH + " characters."
            );
        }

        this.studentPasswordHash = PasswordHasher.hash(studentPassword);
    }

    public boolean checkPassword(String attempt) {
        return PasswordHasher.verify(attempt, studentPasswordHash);
    }

    public String getPasswordHash() {
        return studentPasswordHash;
    }

    public void restorePasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException(
                    "Password hash cannot be empty."
            );
        }

        this.studentPasswordHash = passwordHash;
    }

    protected int getBaseMaxUnits() {
        return BASE_MAX_UNITS_PER_TERM;
    }

    public abstract String getStudentTypeLabel();

    public abstract int getMaxUnitsPerTerm();

    @Override
    public String getText() {
        return studentName + " (" + getStudentTypeLabel()
                + ") - " + program.getProgramCode();
    }
}
