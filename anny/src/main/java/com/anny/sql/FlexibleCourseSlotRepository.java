package com.anny.sql;

import com.anny.data.Database;
import com.anny.model.CourseModel;
import com.anny.model.FlexibleCourseSlotModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FlexibleCourseSlotRepository {

    public List<FlexibleCourseSlotModel> getSlotsForFlowchart(
            int flowchartID,
            Database database) throws SQLException {

        Map<String, FlexibleCourseSlotModel> slots =
                new LinkedHashMap<>();

        String sql = """
                SELECT
                    fs.slot_code,
                    fs.slot_title,
                    fs.default_year,
                    fs.default_term,
                    fsc.course_id
                FROM flowchart_flexible_slot fs
                LEFT JOIN flexible_slot_course fsc
                    ON fs.flowchart_id = fsc.flowchart_id
                    AND fs.slot_code = fsc.slot_code
                WHERE fs.flowchart_id = ?
                ORDER BY fs.default_year, fs.default_term,
                         fs.slot_code, fsc.course_id
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, flowchartID);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    String slotCode = result.getString("slot_code");

                    FlexibleCourseSlotModel slot = slots.get(slotCode);

                    if (slot == null) {

                        slot = new FlexibleCourseSlotModel(
                                slotCode,
                                result.getString("slot_title"),
                                result.getInt("default_year"),
                                result.getInt("default_term")
                        );

                        slots.put(slotCode, slot);
                    }

                    int courseID = result.getInt("course_id");

                    if (!result.wasNull()) {

                        CourseModel course =
                                database.findCourse(courseID);

                        if (course == null) {
                            throw new SQLException(
                                    "Course not found in Database. ID: "
                                            + courseID
                            );
                        }

                        slot.addEligibleCourse(course);
                    }
                }
            }
        }

        return new ArrayList<>(slots.values());
    }
}
