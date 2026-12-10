package com.anny.sql;

import com.anny.model.*;
import com.anny.security.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

public class StudentRepository {

    public StudentModel registerNormal(
            ProgramModel program,
            String universityID,
            String name,
            String email,
            String password,
            int year,
            int term
    ) throws SQLException {

        return register(
                program, universityID, name, email,
                password, year, term, "NORMAL"
        );
    }

    public StudentModel registerIrregular(
            ProgramModel program,
            String universityID,
            String name,
            String email,
            String password,
            int year,
            int term,
            int overloadAllowance
    ) throws SQLException {

        return register(
                program, universityID, name, email,
                password, year, term, "IRREGULAR"
        );
    }

    public StudentModel registerShiftee(
            ProgramModel program,
            String universityID,
            String name,
            String email,
            String password,
            int year,
            int term,
            ProgramModel previousProgram
    ) throws SQLException {

        return register(
                program, universityID, name, email,
                password, year, term, "SHIFTEE"
        );
    }

    private StudentModel register(
            ProgramModel program,
            String universityID,
            String name,
            String email,
            String password,
            int year,
            int term,
            String studentType
    ) throws SQLException {

        if (program == null) {
            throw new IllegalArgumentException("Program cannot be null.");
        }

        String passwordHash = PasswordHasher.hash(password);

        String insertStudent = """
                INSERT INTO student (
                    program_id,
                    university_id,
                    student_name,
                    student_email,
                    student_year,
                    student_term,
                    student_type
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                int studentID;

                try (PreparedStatement statement = connection.prepareStatement(
                        insertStudent,
                        Statement.RETURN_GENERATED_KEYS
                )) {

                    statement.setInt(1, program.getProgramID());
                    statement.setString(2, universityID);
                    statement.setString(3, name);
                    statement.setString(4, email);
                    statement.setInt(5, year);
                    statement.setInt(6, term);
                    statement.setString(7, studentType);

                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException(
                                    "Could not retrieve generated student ID."
                            );
                        }

                        studentID = keys.getInt(1);
                    }
                }

                String insertCredentials = """
                        INSERT INTO student_credentials (
                            student_id,
                            password_hash
                        )
                        VALUES (?, ?)
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(insertCredentials)) {

                    statement.setInt(1, studentID);
                    statement.setString(2, passwordHash);
                    statement.executeUpdate();
                }

                StudentModel student = createStudent(
                        studentID, program, name, email,
                        password, year, term, studentType, false
                );

                student.restorePasswordHash(passwordHash);
                student.setUniversityID(universityID);

                connection.commit();

                return student;

            } catch (Exception e) {
                connection.rollback();

                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }

                if (e instanceof IllegalArgumentException illegalArgument) {
                    throw illegalArgument;
                }

                throw new SQLException("Could not register student.", e);

            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

        private StudentModel createStudent(
                int studentID,
                ProgramModel program,
                String name,
                String email,
                String password,
                int year,
                int term,
                String studentType,
                boolean isPasswordHash
        ) {

        return switch (studentType) {
            case "NORMAL" -> new NormalStudent(
                    studentID, program, name, email,
                    password, year, term, null, isPasswordHash
            );

            case "IRREGULAR" -> new IrregularStudent(
                    studentID, program, name, email,
                    password, year, term, 0, isPasswordHash
            );

            case "SHIFTEE" -> new ShifteeStudent(
                    studentID, program, name, email,
                    password, year, term, null, isPasswordHash
            );

            default -> throw new IllegalArgumentException(
                    "Unknown student type."
            );
        };
    }

    public boolean emailExists(String email) throws SQLException {

        String sql = """
                SELECT 1
                FROM student
                WHERE student_email = ?
                LIMIT 1
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public boolean universityIDExists(String universityID) throws SQLException {

        String sql = """
                SELECT 1
                FROM student
                WHERE university_id = ?
                LIMIT 1
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, universityID);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public StudentModel findByEmail(String email) throws SQLException {

        String sql = """
                SELECT
                    s.student_id,
                    s.program_id,
                    s.university_id,
                    s.student_name,
                    s.student_email,
                    s.student_year,
                    s.student_term,
                    s.student_type,
                    c.password_hash,
                    p.program_code,
                    p.program_name
                FROM student s
                JOIN student_credentials c
                    ON s.student_id = c.student_id
                JOIN program p
                    ON s.program_id = p.program_id
                WHERE s.student_email = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email.trim());

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    return null;
                }

                int studentID = result.getInt("student_id");

                ProgramModel program = new ProgramModel(
                        result.getInt("program_id"),
                        result.getString("program_code"),
                        result.getString("program_name")
                );

                String universityID = result.getString("university_id");
                String name = result.getString("student_name");
                String studentEmail = result.getString("student_email");
                int year = result.getInt("student_year");
                int term = result.getInt("student_term");
                String studentType = result.getString("student_type");
                String passwordHash = result.getString("password_hash");

                StudentModel student = createStudent(
                        studentID, program, name, studentEmail,
                        passwordHash, year, term, studentType, true
                );

                student.setUniversityID(universityID);

                return student;
            }
        }
    }

    public void updatePasswordHash(
            int studentID,
            String passwordHash
    ) throws SQLException {

        String sql = """
                UPDATE student_credentials
                SET password_hash = ?
                WHERE student_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, passwordHash);
            statement.setInt(2, studentID);

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated == 0) {
                throw new SQLException(
                        "No password credentials found for this student."
                );
            }
        }
    }
}
