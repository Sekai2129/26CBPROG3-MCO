package com.anny.sql;

import com.anny.model.ProgramModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProgramRepository {

    public List<ProgramModel> getVerifiedPrograms() throws SQLException {

        List<ProgramModel> programs = new ArrayList<>();

        String sql = """
                SELECT DISTINCT
                    p.program_id,
                    p.program_code,
                    p.program_name
                FROM program p
                JOIN flowchart f
                    ON p.program_id = f.program_id
                WHERE f.verification_status = 'VERIFIED'
                ORDER BY p.program_name
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                ProgramModel program = new ProgramModel(
                        result.getInt("program_id"),
                        result.getString("program_code"),
                        result.getString("program_name")
                );

                programs.add(program);
            }
        }

        return programs;
    }
}
