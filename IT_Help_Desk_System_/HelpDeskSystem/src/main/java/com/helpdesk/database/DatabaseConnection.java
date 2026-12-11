package com.helpdesk.database;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/helpdesk_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Manila";

    private static String[] credentials() throws SQLException {
        Properties properties = new Properties();
        try (FileInputStream input = new FileInputStream("database.properties")) {
            properties.load(input);
        } catch (IOException e) {
            throw new SQLException("Cannot find database.properties. Copy database.properties.example, rename it database.properties, and enter your MySQL password.", e);
        }
        String user = properties.getProperty("db.user", "root").trim();
        String password = properties.getProperty("db.password", "");
        if (password.isBlank()) throw new SQLException("The MySQL password is blank. Enter it in database.properties.");
        return new String[]{user, password};
    }

    public static Connection getConnection() throws SQLException {
        String[] login = credentials();
        return DriverManager.getConnection(URL, login[0], login[1]);
    }
}
