package com.anny.sql;

import com.anny.data.Database;
import com.anny.model.CourseModel;
import com.anny.model.FlowchartCourseModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FlowchartCourseRepository {

    public List<FlowchartCourseModel> getCoursesForFlowchart(
            int flowchartID,
            Database database) throws SQLException {

        List<FlowchartCourseModel> flowchartCourses =
                new ArrayList<>();

        String sql = """
                SELECT
                    course_id,
                    default_year,
                    default_term
                FROM flowchart_course
                WHERE flowchart_id = ?
                ORDER BY default_year, default_term
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, flowchartID);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    int courseID = result.getInt("course_id");

                    CourseModel course = database.findCourse(courseID);

                    if (course == null) {
                        throw new SQLException(
                                "Course not found in Database. ID: "
                                        + courseID
                        );
                    }

                    FlowchartCourseModel flowchartCourse =
                            new FlowchartCourseModel(
                                    course,
                                    result.getInt("default_year"),
                                    result.getInt("default_term")
                            );

                    flowchartCourses.add(flowchartCourse);
                }
            }
        }

        return flowchartCourses;
    }
}
