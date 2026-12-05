package com.anny.service;

import com.anny.data.Database;
import com.anny.model.*;

/**
 * Process 1.0 (Authenticate User).
 * No GUI code here. Methods that can fail return a String:
 *   null = it worked, otherwise = a message the View can show
 */
public class LoginController {

    private final Database db;
    private StudentModel currentStudent;     // who is logged in (null if nobody)

    public LoginController(Database db) {
        this.db = db;
    }

    /** Returns null on success, otherwise a message to show */
    public String login(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            return "Please enter your email and password.";
        }
        StudentModel student = db.findStudentByEmail(email);
        // One message for both cases, so it doesn't reveal which emails exist.
        if (student == null || !student.checkPassword(password)) {
            return "Incorrect email or password.";
        }
        currentStudent = student;
        return null;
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
        try {
            currentStudent.setStudentPassword(newPassword);   
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }
}