package com.anny.service;

import com.anny.data.Database;
import com.anny.model.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Manage students: add, view, search, update, delete, plus the summary report
 * No GUI code here. Methods that can fail return a String:
 *   null = it worked, otherwise = a message the View can show
 *
 * Every call that can throw IllegalArgumentException from the model
 * (constructors and setters) is in try/catch here.
 *
 * DELETE RULE: deleting a student who still has a plan is BLOCKED,
 * unless the caller confirms with deleteStudent(id, true), which deletes the plan too.
 */
public class StudentController {

    private final Database db;

    public StudentController(Database db) {
        this.db = db;
    }




    // Methods for adding Students of different types. 

    public String addNormalStudent(String name, String email, String password,
                                   int programID, int year, int term, String blockSection) {
        ProgramModel program = db.findProgram(programID);
        if (program == null) {
            return "Program not found.";
        }
        try {
            StudentModel student = new NormalStudent(db.nextStudentID(), program, name,
                    email, password, year, term, blockSection);
            db.addStudent(student);
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }


    public String addIrregularStudent(String name, String email, String password,
                                      int programID, int year, int term, int unitOverloadAllowance) {
        ProgramModel program = db.findProgram(programID);
        if (program == null) {
            return "Program not found.";
        }
        try {
            StudentModel student = new IrregularStudent(db.nextStudentID(), program, name,
                    email, password, year, term, unitOverloadAllowance);
            db.addStudent(student);
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }


    public String addShifteeStudent(String name, String email, String password,
                                    int programID, int year, int term, int previousProgramID) {
        ProgramModel program = db.findProgram(programID);
        ProgramModel previous = db.findProgram(previousProgramID);
        if (program == null || previous == null) {
            return "Program not found.";
        }
        try {
            StudentModel student = new ShifteeStudent(db.nextStudentID(), program, name,
                    email, password, year, term, previous);
            db.addStudent(student);
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }





    // Methods that view and search Students

    public List<StudentModel> getAllStudents() {
        return db.getAllStudents();
    }

    public StudentModel findStudent(int studentID) {
        return db.findStudent(studentID);
    }

    /** Matches name, email, program code, student type or exact ID. Empty keyword = everyone */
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






    // Methods that update Student Information

    /** Updates name, email, year and term together. All-or-nothing. */
    public String updateStudent(int studentID, String name, String email, int year, int term) {
        StudentModel student = db.findStudent(studentID);
        if (student == null) {
            return "Student not found.";
        }
        // Remember the old values, in case a later setter rejects its value.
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
            // Put the old values back so a half-finished update never stays.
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





    // Methods related to Deleting Students

    /** True if the student has a plan The view can use this to ask "delete the plan too?" */
    public boolean hasPlan(int studentID) {
        return db.findPlanByStudent(studentID) != null;
    }

    /** Blocks the deletion if the student still has a plan */
    public String deleteStudent(int studentID) {
        return deleteStudent(studentID, false);
    }



    /** With deletePlanToo = true (the user confirmed), the plan is removed with the student */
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






    // Summary Report

    /** Counts by entity, by type, and the overall computed total */
    public String getSummaryReport() {
        ArrayList<String> typeNames = new ArrayList<>();
        ArrayList<Integer> typeCounts = new ArrayList<>();
        int totalUnits = 0;

        List<AnnotatedFlowchartModel> plans = db.getAllPlans();
        for (AnnotatedFlowchartModel plan : plans) {
            totalUnits += plan.getCountedUnits();
            for (AnnotatedCourseModel ac : plan.getCourses()) {
                String label = ac.getTypeLabel();          // each subclass answers for itself
                int index = typeNames.indexOf(label);      // -1 means "not seen yet"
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