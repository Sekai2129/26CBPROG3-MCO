package com.anny.sql;

import com.anny.data.Database;
import com.anny.model.CourseModel;
import com.anny.model.CourseRequisiteModel;
import com.anny.model.RequisiteType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CourseRequisiteRepository {

    public void loadRequisites(Database database) throws SQLException {

        String sql = """
                SELECT
                    course_id,
                    required_course_id,
                    requisite_type
                FROM course_requisite
                ORDER BY course_id, required_course_id
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                int courseID = result.getInt("course_id");
                int requiredCourseID =
                        result.getInt("required_course_id");

                CourseModel course = database.findCourse(courseID);
                CourseModel requiredCourse =
                        database.findCourse(requiredCourseID);

                if (course == null || requiredCourse == null) {
                    throw new SQLException(
                            "Missing course while loading requisites. "
                                    + "Course ID: " + courseID
                                    + ", Required Course ID: "
                                    + requiredCourseID
                    );
                }

                RequisiteType type;

                try {
                    type = RequisiteType.valueOf(
                            result.getString("requisite_type")
                    );
                } catch (IllegalArgumentException e) {
                    throw new SQLException(
                            "Invalid requisite type for course ID: "
                                    + courseID,
                            e
                    );
                }

                CourseRequisiteModel requisite =
                        new CourseRequisiteModel(
                                course,
                                requiredCourse,
                                type
                        );

                course.addRequisite(requisite);
            }
        }
    }
}
