package com.anny.sql;

import com.anny.model.FlowchartModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FlowchartRepository {

    public List<FlowchartModel> getVerifiedFlowchartsForProgram(
            int programID) throws SQLException {

        List<FlowchartModel> flowcharts = new ArrayList<>();

        String sql = """
                SELECT
                    flowchart_id,
                    program_id,
                    curriculum_year,
                    min_units
                FROM flowchart
                WHERE program_id = ?
                AND verification_status = 'VERIFIED'
                ORDER BY curriculum_year
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, programID);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    FlowchartModel flowchart = new FlowchartModel(
                            result.getInt("flowchart_id"),
                            result.getInt("program_id"),
                            result.getInt("curriculum_year"),
                            result.getInt("min_units")
                    );

                    flowcharts.add(flowchart);
                }
            }
        }

        return flowcharts;
    }
}
