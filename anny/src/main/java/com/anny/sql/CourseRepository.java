package com.anny.sql;

import com.anny.model.CourseModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CourseRepository {

    public List<CourseModel> getAllCourses() throws SQLException {

        List<CourseModel> courses = new ArrayList<>();

        String sql = """
                SELECT
                    course_id,
                    course_code,
                    course_title,
                    academic_units,
                    non_academic_units
                FROM course
                ORDER BY course_code
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                CourseModel course = new CourseModel(
                        result.getInt("course_id"),
                        result.getString("course_code"),
                        result.getString("course_title"),
                        result.getInt("academic_units"),
                        result.getInt("non_academic_units")
                );

                courses.add(course);
            }
        }

        return courses;
    }
}
