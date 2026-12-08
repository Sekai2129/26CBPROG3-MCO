package com.anny.sql;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConnectionTest {

    public static void main(String[] args) {

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection != null && connection.isValid(5)) {
                System.out.println("Successfully connected to Anny's database!");
                System.out.println("Database: " +
                        connection.getCatalog());
            }

        } catch (SQLException e) {
            System.out.println("Database connection failed.");
            System.out.println("Error: " + e.getMessage());
        }
    }
}
