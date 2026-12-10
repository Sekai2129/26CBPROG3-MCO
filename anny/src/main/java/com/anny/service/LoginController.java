package com.anny.service;

import com.anny.data.Database;
import com.anny.model.*;

import com.anny.sql.StudentRepository;
import java.sql.SQLException;

/**
 * Process 1.0 (Authenticate User).
 * No GUI code here. Methods that can fail return a String:
 *   null = it worked, otherwise = a message the View can show
 */
public class LoginController {

    private final Database db;
    private StudentModel currentStudent;     // who is logged in (null if nobody)
    private final StudentRepository studentRepository;

    public LoginController(Database db) {
        this.db = db;
        this.studentRepository = new StudentRepository();
    }

    /** Returns null on success, otherwise a message to show */
    public String login(String email, String password) {

        if (email == null || email.isBlank()
                || password == null || password.isEmpty()) {
            return "Please enter your email and password.";
        }

        try {
            StudentModel student = studentRepository.findByEmail(email);

            if (student == null || !student.checkPassword(password)) {
                return "Incorrect email or password.";
            }

            // Add the authenticated student to the in-memory database.
            if (db.findStudent(student.getStudentID()) == null) {
                db.addStudent(student);
            }

            currentStudent = student;
            return null;

        } catch (SQLException e) {
            e.printStackTrace();
            return "Unable to connect to the database. Please try again.";
        }
    }

    public StudentModel getCurrentStudent() {
        return currentStudent;
    }

    public boolean isLoggedIn() {
        return currentStudent != null;
    }

    public void logout() {
        currentStudent = null;
    }

    /** Returns null on success, otherwise a message to show. */
    public String changePassword(String oldPassword, String newPassword) {

        if (currentStudent == null) {
            return "Please log in first.";
        }

        if (!currentStudent.checkPassword(oldPassword)) {
            return "Your current password is incorrect.";
        }

        String oldHash = currentStudent.getPasswordHash();

        try {
            // Generate the new password hash.
            currentStudent.setStudentPassword(newPassword);

            // Save the new hash to MySQL.
            studentRepository.updatePasswordHash(
                    currentStudent.getStudentID(),
                    currentStudent.getPasswordHash()
            );

            return null;

        } catch (IllegalArgumentException e) {
            currentStudent.restorePasswordHash(oldHash);
            return e.getMessage();

        } catch (SQLException e) {
            // Restore the old hash if the database update fails.
            currentStudent.restorePasswordHash(oldHash);
            e.printStackTrace();

            return "Unable to update your password. Please try again.";
        }
    }
}