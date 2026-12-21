/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.healthfirstpims;

/**
 *
 * @author busin
 */

import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginPage extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    // Constructor name must match the class name
    public LoginPage() {

           setTitle("HealthFirst Pharmacy Login");
        setSize(400, 220);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(3, 2, 10, 10));

        JLabel usernameLabel = new JLabel("Username:");
        JLabel passwordLabel = new JLabel("Password:");

        usernameField = new JTextField();
        passwordField = new JPasswordField();
        loginButton = new JButton("Login");

        add(usernameLabel);
        add(usernameField);

        add(passwordLabel);
        add(passwordField);

        add(new JLabel(""));
        add(loginButton);

        loginButton.addActionListener(e -> loginUser());
    }

    private void loginUser() {

        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your username and password."
            );

            return;
        }

        String sql =
                "SELECT user_id, role, full_name FROM users "
        + "WHERE username = ? AND password = ?";
                
                

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement statement = conn.prepareStatement(sql)
        ) {

            statement.setString(1, username);
            statement.setString(2, password);

            ResultSet results = statement.executeQuery();

            if (results.next()) {
                int userId = results.getInt("user_id");

                String role = results.getString("role");
                String fullName = results.getString("full_name");

                JOptionPane.showMessageDialog(
                        this,
                        "Welcome " + fullName
                );

                if (role.equals("Admin")) {

                    Adminpage Adminpage = new Adminpage();
                    Adminpage.setVisible(true);

                } else if (role.equals("Cashier")) {
                        CashierPage CashierPage =
                                new CashierPage(userId);
                        CashierPage.setVisible(true);

                }

                // Close the login window
                dispose();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Incorrect username or password."
                );
            }

            results.close();

        } catch (ClassNotFoundException | SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Database error: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        LoginPage loginPage = new LoginPage();
        loginPage.setVisible(true);
    }
}
    

