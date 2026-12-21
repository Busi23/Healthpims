/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.healthfirstpims;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/healthfirst_pims";

    private static final String USERNAME = "root";

    private static final String PASSWORD =
            "busisql@2316";

    public static Connection getConnection()
            throws ClassNotFoundException, SQLException {

        // Load the MySQL JDBC driver
        Class.forName("com.mysql.cj.jdbc.Driver");

        // Open and return the connection
        Connection conn = DriverManager.getConnection(
                URL,
                USERNAME,
                PASSWORD
        );

        return conn;
    }
}
