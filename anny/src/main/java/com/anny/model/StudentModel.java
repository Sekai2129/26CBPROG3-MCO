package com.anny.model;

/**
 * ABSTRACT parent of all student types
 *  Subclasses add their own attribute and decide their own unit limit and type label
 *
 * Abstract:     getStudentTypeLabel() and getUnitLimit() are abstract
 * Concrete:     getText() from Displayable Interface
 */
public abstract class StudentModel implements Displayable {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private static final int BASE_MAX_UNITS_PER_TERM = 22;

    private final int studentID;             // no setter: IDs never change
    private final ProgramModel program;      // the program the student is enrolled in
    private String studentName;
    private String studentEmail;
    private String studentPassword;
    private int studentYear;                 // current year
    private int studentTerm;                 // current term
    private String universityID = "";

    // protected: only subclasses call this, through super(...)
    protected StudentModel(int studentID, ProgramModel program, String studentName,
                           String studentEmail, String studentPassword,
                           int studentYear, int studentTerm) {
        if (program == null) {
            throw new IllegalArgumentException("A student must belong to a program.");
        }
        this.studentID = studentID;
        this.program = program;

        // These setters have validation insde of the methods so no need to repeat the same one in the constructor
        setStudentName(studentName);
        setStudentEmail(studentEmail);
        setStudentPassword(studentPassword);
        setStudentYear(studentYear);
        setStudentTerm(studentTerm);
    }

    // Getters
    public int getStudentID() {
        return studentID;
    }

    public ProgramModel getProgram() {
        return program;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentEmail() {
        return studentEmail;
    }

    public int getStudentYear() {
        return studentYear;
    }

    public int getStudentTerm() {
        return studentTerm;
    }

    // The subclasses build off from the base max units
    protected int getBaseMaxUnits() {
        return BASE_MAX_UNITS_PER_TERM;
    }

    public String getUniversityID() {
        return universityID;
    }

    public void setUniversityID(String universityID) {

        if (universityID == null || universityID.isBlank()) {
            this.universityID = "";
            return;
        }

        String normalized = universityID
                .trim()
                .replaceFirst("(?i)^ID\\s*", "");

        if (!normalized.matches("\\d{8}")) {
            throw new IllegalArgumentException(
                    "University ID must contain 8 digits."
            );
        }

        this.universityID = normalized;
    }




    //These are the setters that contain validation that is only present in this Parent class not in its children, used in the Constructor
    public final void setStudentName(String studentName) {
        if (studentName == null || studentName.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.studentName = studentName.trim();
    }

    public final void setStudentEmail(String studentEmail) {
        if (studentEmail == null || !studentEmail.contains("@")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        this.studentEmail = studentEmail.trim();
    }

    public final void setStudentPassword(String studentPassword) {
        if (studentPassword == null || studentPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        this.studentPassword = studentPassword;
    }

    public final void setStudentYear(int studentYear) {
        if (studentYear < 1) {
            throw new IllegalArgumentException("Year must be 1 or higher.");
        }
        this.studentYear = studentYear;
    }

    public final void setStudentTerm(int studentTerm) {
        if (studentTerm < 1) {
            throw new IllegalArgumentException("Term must be 1 or higher.");
        }
        this.studentTerm = studentTerm;
    }

    /** There is no getPassword(). Other classes can only ask "is this the password?" */
    public boolean checkPassword(String attempt) {
        return studentPassword.equals(attempt);
    }

    public String getPasswordForStorage() {
        return studentPassword;
    }

  

    // Abstract methods to be overwritten 
    public abstract String getStudentTypeLabel();

    public abstract int getMaxUnitsPerTerm();





    //The interface method
    @Override
    public String getText() {
        return studentName + " (" + getStudentTypeLabel() + ") - " + program.getProgramCode();
    }

   
}