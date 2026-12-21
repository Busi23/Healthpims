/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.healthfirstpims;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class UserPage extends JFrame {

    // These fields are used to enter cashier information
    private JTextField fullNameField;
    private JTextField usernameField;
    private JPasswordField passwordField;

    // This table displays the cashier accounts
    private JTable userTable;
    private DefaultTableModel tableModel;

    // This stores the ID of the selected cashier
    private int selectedUserId = -1;

    public UserPage() {

        // Setting up the user management window
        setTitle("Manage Cashier Accounts");
        setSize(700, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Creating the input fields
        fullNameField = new JTextField();
        usernameField = new JTextField();
        passwordField = new JPasswordField();

        // Creating the cashier form
        JPanel formPanel = new JPanel(
                new GridLayout(3, 2, 5, 5)
        );

        formPanel.add(new JLabel("Full Name:"));
        formPanel.add(fullNameField);

        formPanel.add(new JLabel("Username:"));
        formPanel.add(usernameField);

        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);

        add(formPanel, BorderLayout.NORTH);

        // These are the table headings
        String[] columns = {
            "User ID",
            "Username",
            "Role",
            "Full Name"
        };

        // Creating the user table
        tableModel = new DefaultTableModel(columns, 0);
        userTable = new JTable(tableModel);

        add(
                new JScrollPane(userTable),
                BorderLayout.CENTER
        );

        // Creating the buttons
        JButton addButton = new JButton("Add Cashier");
        JButton updateButton = new JButton("Update Cashier");
        JButton deleteButton = new JButton("Delete Cashier");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Telling the buttons what to do
        addButton.addActionListener(e -> addCashier());
        updateButton.addActionListener(e -> updateCashier());
        deleteButton.addActionListener(e -> deleteCashier());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> loadCashiers());

        /*
         * When the admin selects a cashier,
         * their information will appear in the fields.
         */
        userTable.getSelectionModel()
                .addListSelectionListener(e -> {

            int row = userTable.getSelectedRow();

            if (row != -1) {

                selectedUserId =
                        Integer.parseInt(
                                userTable
                                        .getValueAt(row, 0)
                                        .toString()
                        );

                usernameField.setText(
                        userTable.getValueAt(row, 1).toString()
                );

                fullNameField.setText(
                        userTable.getValueAt(row, 3).toString()
                );

                /*
                 * The password is not displayed in the table.
                 * The admin must enter a new password when updating.
                 */
                passwordField.setText("");
            }
        });

        // Loading the cashier accounts when the page opens
        loadCashiers();
    }

    // This method displays all the cashier accounts
    private void loadCashiers() {

        // Removing the old rows before loading them again
        tableModel.setRowCount(0);

        String sql =
                "SELECT user_id, username, role, full_name "
                + "FROM users WHERE role = 'Cashier'";

        try (
            Connection conn =
                    DatabaseConnection.getConnection();

            Statement statement =
                    conn.createStatement();

            ResultSet results =
                    statement.executeQuery(sql)
        ) {

            // Reading each cashier returned by MySQL
            while (results.next()) {

                Object[] cashier = {
                    results.getInt("user_id"),
                    results.getString("username"),
                    results.getString("role"),
                    results.getString("full_name")
                };

                tableModel.addRow(cashier);
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load cashiers: "
                    + e.getMessage()
            );
        }
    }

    // This method creates a new cashier account
    private void addCashier() {

        String fullName = fullNameField.getText();
        String username = usernameField.getText();
        String password =
                new String(passwordField.getPassword());

        // Checking that the admin completed all the fields
        if (fullName.isEmpty()
                || username.isEmpty()
                || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please complete all fields."
            );

            return;
        }

        String sql = "INSERT INTO users "
                + "(username, password, role, full_name) "
                + "VALUES (?, ?, 'Cashier', ?)";

        try (
            Connection conn =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    conn.prepareStatement(sql)
        ) {

            statement.setString(1, username);
            statement.setString(2, password);
            statement.setString(3, fullName);

            // Running the INSERT statement
            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Cashier account created successfully."
            );

            clearFields();
            loadCashiers();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not create cashier: "
                    + e.getMessage()
            );
        }
    }

    // This method updates a selected cashier
    private void updateCashier() {

        if (selectedUserId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a cashier first."
            );

            return;
        }

        String fullName = fullNameField.getText();
        String username = usernameField.getText();
        String password =
                new String(passwordField.getPassword());

        // A new password must be entered when updating
        if (fullName.isEmpty()
                || username.isEmpty()
                || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter the full name, username and new password."
            );

            return;
        }

        String sql = "UPDATE users SET "
                + "username = ?, password = ?, full_name = ? "
                + "WHERE user_id = ? AND role = 'Cashier'";

        try (
            Connection conn =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    conn.prepareStatement(sql)
        ) {

            statement.setString(1, username);
            statement.setString(2, password);
            statement.setString(3, fullName);
            statement.setInt(4, selectedUserId);

            // Running the UPDATE statement
            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Cashier account updated successfully."
            );

            clearFields();
            loadCashiers();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not update cashier: "
                    + e.getMessage()
            );
        }
    }

    // This method deletes the selected cashier
    private void deleteCashier() {

        if (selectedUserId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a cashier first."
            );

            return;
        }

        // Asking the admin to confirm the deletion
        int answer = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this cashier?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
                "DELETE FROM users "
                + "WHERE user_id = ? AND role = 'Cashier'";

        try (
            Connection conn =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    conn.prepareStatement(sql)
        ) {

            statement.setInt(1, selectedUserId);

            // Running the DELETE statement
            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Cashier account deleted successfully."
            );

            clearFields();
            loadCashiers();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not delete cashier.\n"
                    + "The cashier may be linked to an existing sale.\n"
                    + e.getMessage()
            );
        }
    }

    // This method clears all the fields
    private void clearFields() {

        fullNameField.setText("");
        usernameField.setText("");
        passwordField.setText("");

        selectedUserId = -1;
        userTable.clearSelection();
    }
}
