package com.anny.sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://annydb-daz54t.db.enzonic.com:3306/main?sslMode=REQUIRED";

    private static final String USER =
            System.getenv("ANNY_DB_USER");

    private static final String PASSWORD =
            System.getenv("ANNY_DB_PASSWORD");

    public static Connection getConnection() throws SQLException {

        if (USER == null || PASSWORD == null) {
            throw new SQLException(
                    "Database credentials are not configured."
            );
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}