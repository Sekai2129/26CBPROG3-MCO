package com.anny.service;

import com.anny.data.Database;
import com.anny.data.DatabaseStorage;
import com.anny.model.*;

import com.anny.sql.StudentRepository;
import java.sql.SQLException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Manage students: add, view, search, update, delete, plus the summary report.
 * No GUI code here. Methods that can fail return a String:
 * null = it worked, otherwise = a message the View can show.
 */
public class StudentController {

    private final Database db;
    private final DatabaseStorage storage;
    private final StudentRepository studentRepository;

    public StudentController(Database db, DatabaseStorage storage) {
        this.db = db;
        this.storage = storage;
        this.studentRepository = new StudentRepository();
    }

    private String saveAccounts() {
        try {
            storage.save(db);
            return null;
        } catch (IOException e) {
            return "Account could not be saved: " + e.getMessage();
        }
    }

    // Methods for adding students of different types.

    public String addNormalStudent(
            String universityID,
            String name,
            String email,
            String password,
            int programID
    ) {
        try {
            String normalizedID = normalizeUniversityID(universityID);

            ProgramModel program = db.findProgram(programID);

            if (program == null) {
                return "Program not found.";
            }

            if (studentRepository.emailExists(email.trim())) {
                return "An account with this email already exists.";
            }

            if (studentRepository.universityIDExists(normalizedID)) {
                return "An account with this university ID already exists.";
            }

            int year = AcademicCalendar.getYearLevel(normalizedID);
            int term = AcademicCalendar.getCurrentTerm();

            StudentModel student = studentRepository.registerNormal(
                    program, normalizedID, name, email.trim(),
                    password, year, term
            );

            db.addStudent(student);

            return null;

        } catch (IllegalArgumentException e) {
            return e.getMessage();
        } catch (SQLException e) {
            return "Account could not be registered: " + e.getMessage();
        }
    }

    public String addIrregularStudent(
            String universityID,
            String name,
            String email,
            String password,
            int programID
    ) {
        try {
            String normalizedID = normalizeUniversityID(universityID);

            ProgramModel program = db.findProgram(programID);

            if (program == null) {
                return "Program not found.";
            }

            if (studentRepository.emailExists(email.trim())) {
                return "An account with this email already exists.";
            }

            if (studentRepository.universityIDExists(normalizedID)) {
                return "An account with this university ID already exists.";
            }

            int year = AcademicCalendar.getYearLevel(normalizedID);
            int term = AcademicCalendar.getCurrentTerm();

            StudentModel student = studentRepository.registerIrregular(
                    program, normalizedID, name, email.trim(),
                    password, year, term, 0
            );

            db.addStudent(student);

            return null;

        } catch (IllegalArgumentException e) {
            return e.getMessage();
        } catch (SQLException e) {
            return "Account could not be registered: " + e.getMessage();
        }
    }

    public String addShifteeStudent(
            String universityID,
            String name,
            String email,
            String password,
            int programID,
            int previousProgramID
    ) {
        try {
            String normalizedID = normalizeUniversityID(universityID);

            ProgramModel program = db.findProgram(programID);
            ProgramModel previous = db.findProgram(previousProgramID);

            if (program == null || previous == null) {
                return "Program not found.";
            }

            if (studentRepository.emailExists(email.trim())) {
                return "An account with this email already exists.";
            }

            if (studentRepository.universityIDExists(normalizedID)) {
                return "An account with this university ID already exists.";
            }

            int year = AcademicCalendar.getYearLevel(normalizedID);
            int term = AcademicCalendar.getCurrentTerm();

            StudentModel student = studentRepository.registerShiftee(
                    program, normalizedID, name, email.trim(),
                    password, year, term, previous
            );

            db.addStudent(student);

            return null;

        } catch (IllegalArgumentException e) {
            return e.getMessage();
        } catch (SQLException e) {
            return "Account could not be registered: " + e.getMessage();
        }
    }

    private boolean universityIDExists(String universityID) {
        for (StudentModel student : db.getAllStudents()) {
            if (universityID.equals(student.getUniversityID())) {
                return true;
            }
        }

        return false;
    }

    private String normalizeUniversityID(String universityID) {
        if (universityID == null) {
            throw new IllegalArgumentException(
                    "Please enter your university ID."
            );
        }

        String normalized = universityID.trim()
                .replaceFirst("(?i)^ID\\s*", "");

        if (!normalized.matches("\\d{8}")) {
            throw new IllegalArgumentException(
                    "Please enter a valid 8-digit university ID."
            );
        }

        return normalized;
    }

    // Methods that view and search students.

    public List<StudentModel> getAllStudents() {
        return db.getAllStudents();
    }

    public StudentModel findStudent(int studentID) {
        return db.findStudent(studentID);
    }

    /** Matches name, email, program code, student type or exact ID. */
    public List<StudentModel> searchStudents(String keyword) {
        String k = (keyword == null) ? "" : keyword.trim().toLowerCase();
        List<StudentModel> result = new ArrayList<>();

        for (StudentModel s : db.getAllStudents()) {
            if (k.isEmpty()
                    || s.getStudentName().toLowerCase().contains(k)
                    || s.getStudentEmail().toLowerCase().contains(k)
                    || s.getProgram().getProgramCode().toLowerCase().contains(k)
                    || s.getStudentTypeLabel().toLowerCase().contains(k)
                    || String.valueOf(s.getStudentID()).equals(k)) {
                result.add(s);
            }
        }

        return result;
    }

    // Methods that update student information.

    /** Updates name, email, year and term together. All-or-nothing. */
    public String updateStudent(
            int studentID,
            String name,
            String email,
            int year,
            int term
    ) {
        StudentModel student = db.findStudent(studentID);

        if (student == null) {
            return "Student not found.";
        }

        String oldName = student.getStudentName();
        String oldEmail = student.getStudentEmail();
        int oldYear = student.getStudentYear();
        int oldTerm = student.getStudentTerm();

        try {
            student.setStudentName(name);
            student.setStudentEmail(email);
            student.setStudentYear(year);
            student.setStudentTerm(term);
            return null;

        } catch (IllegalArgumentException e) {
            student.setStudentName(oldName);
            student.setStudentEmail(oldEmail);
            student.setStudentYear(oldYear);
            student.setStudentTerm(oldTerm);
            return e.getMessage();
        }
    }

    public String resetPassword(int studentID, String newPassword) {
        StudentModel student = db.findStudent(studentID);

        if (student == null) {
            return "Student not found.";
        }

        try {
            student.setStudentPassword(newPassword);
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    // Methods related to deleting students.

    public boolean hasPlan(int studentID) {
        return db.findPlanByStudent(studentID) != null;
    }

    public String deleteStudent(int studentID) {
        return deleteStudent(studentID, false);
    }

    public String deleteStudent(int studentID, boolean deletePlanToo) {
        if (db.findStudent(studentID) == null) {
            return "Student not found.";
        }

        if (hasPlan(studentID)) {
            if (!deletePlanToo) {
                return "This student still has a plan. Confirm to delete the student and the plan.";
            }

            db.deletePlanOf(studentID);
        }

        db.deleteStudent(studentID);
        return null;
    }

    // Summary report.

    public String getSummaryReport() {
        ArrayList<String> typeNames = new ArrayList<>();
        ArrayList<Integer> typeCounts = new ArrayList<>();
        int totalUnits = 0;

        List<AnnotatedFlowchartModel> plans = db.getAllPlans();

        for (AnnotatedFlowchartModel plan : plans) {
            totalUnits += plan.getCountedUnits();

            for (AnnotatedCourseModel ac : plan.getCourses()) {
                String label = ac.getTypeLabel();
                int index = typeNames.indexOf(label);

                if (index == -1) {
                    typeNames.add(label);
                    typeCounts.add(1);
                } else {
                    typeCounts.set(index, typeCounts.get(index) + 1);
                }
            }
        }

        String report = "Students: " + db.getAllStudents().size() + "\n"
                + "Plans: " + plans.size() + "\n"
                + "Placed courses by type:\n";

        for (int i = 0; i < typeNames.size(); i++) {
            report += "  " + typeNames.get(i) + ": " + typeCounts.get(i) + "\n";
        }

        report += "Total counted units across all plans: " + totalUnits;
        return report;
    }
}
