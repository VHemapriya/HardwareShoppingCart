package com.inventory.Database;

import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.sql.*;
import java.util.Properties;

public class ConnectionFactory {
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/inventory";
    private String username;
    private String password;

    private Connection conn;
    private Statement statement;
    private ResultSet resultSet;

    public ConnectionFactory() {
        try {
            // Load database credentials from XML
            Properties prop = new Properties();
            prop.loadFromXML(new FileInputStream("lib/DBCredentials.xml"));

            username = prop.getProperty("username");
            password = prop.getProperty("password");

            // Load MySQL Driver
            Class.forName(DRIVER);

            // Establish Connection
            conn = DriverManager.getConnection(URL, username, password);
            statement = conn.createStatement();
            System.out.println("Database connected successfully.");

        } catch (IOException e) {
            System.err.println("Error loading database credentials: " + e.getMessage());
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public Connection getConn() {
        try {
            if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection(URL, username, password);
                System.out.println("Reconnected to the database.");
            }
        } catch (SQLException e) {
            System.err.println("Reconnection failed: " + e.getMessage());
            e.printStackTrace();
        }
        return conn;
    }

    public boolean addUser(String name, String location, String phone, String username, String password, String userType) {
        try {
            String query = "INSERT INTO users (name, location, phone, username, password, usertype) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, location);
            ps.setString(3, phone);
            ps.setString(4, username);
            ps.setString(5, password); // already encrypted from frontend
            ps.setString(6, userType);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean checkLogin(String username, String password, String userType) {
        String hashedPassword = encryptPass(password); // hash the input password

        String queryHashed = "SELECT * FROM users WHERE username='" + username +
                "' AND password='" + hashedPassword +
                "' AND usertype='" + userType + "' LIMIT 1";

        String queryPlain = "SELECT * FROM users WHERE username='" + username +
                "' AND password='" + password +
                "' AND usertype='" + userType + "' LIMIT 1";

        try {
            if (this.conn == null || this.conn.isClosed()) {
                this.conn = this.getConn();
            }

            if (this.conn != null) {
                this.statement = this.conn.createStatement();

                // First try with hashed password
                this.resultSet = this.statement.executeQuery(queryHashed);
                if (this.resultSet.next()) return true;

                // If not matched, try with plain password
                this.resultSet = this.statement.executeQuery(queryPlain);
                return this.resultSet.next();
            }
        } catch (SQLException var7) {
            System.err.println("Error executing login query: " + var7.getMessage());
            var7.printStackTrace();
        }

        return false;
    }



    private String encryptPass(String pass) {
        try {
            MessageDigest mDigest = MessageDigest.getInstance("MD5");
            mDigest.update(pass.getBytes());
            return new BigInteger(1, mDigest.digest()).toString(16);
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }
}
