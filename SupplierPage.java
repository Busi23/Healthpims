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
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class SupplierPage extends JFrame {

    // These are the fields where the admin enters supplier information
    private JTextField nameField;
    private JTextField contactField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField addressField;

    // This table will display all the suppliers
    private JTable supplierTable;
    private DefaultTableModel tableModel;

    // This stores the ID of the supplier selected in the table
    private int selectedSupplierId = -1;

    public SupplierPage() {

        // Setting up the supplier window
        setTitle("Manage Suppliers");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Creating the input fields
        nameField = new JTextField();
        contactField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        addressField = new JTextField();

        // Creating the form
        JPanel formPanel = new JPanel(
                new GridLayout(5, 2, 5, 5)
        );

        formPanel.add(new JLabel("Supplier Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Contact Person:"));
        formPanel.add(contactField);

        formPanel.add(new JLabel("Phone Number:"));
        formPanel.add(phoneField);

        formPanel.add(new JLabel("Email Address:"));
        formPanel.add(emailField);

        formPanel.add(new JLabel("Address:"));
        formPanel.add(addressField);

        add(formPanel, BorderLayout.NORTH);

        // These are the headings that will appear in the table
        String[] columns = {
            "ID",
            "Supplier Name",
            "Contact Person",
            "Phone",
            "Email",
            "Address"
        };

        // Creating the supplier table
        tableModel = new DefaultTableModel(columns, 0);
        supplierTable = new JTable(tableModel);

        // The scroll pane allows us to scroll through the table
        JScrollPane scrollPane =
                new JScrollPane(supplierTable);

        add(scrollPane, BorderLayout.CENTER);

        // Creating the buttons
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Telling each button which method it must run
        addButton.addActionListener(e -> addSupplier());
        updateButton.addActionListener(e -> updateSupplier());
        deleteButton.addActionListener(e -> deleteSupplier());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> loadSuppliers());

        /*
         * When the admin selects a supplier from the table,
         * that supplier's information will appear in the fields.
         */
        supplierTable.getSelectionModel()
                .addListSelectionListener(e -> {

            int row = supplierTable.getSelectedRow();

            if (row != -1) {

                selectedSupplierId =
                        Integer.parseInt(
                                supplierTable
                                        .getValueAt(row, 0)
                                        .toString()
                        );

                nameField.setText(
                        supplierTable.getValueAt(row, 1).toString()
                );

                contactField.setText(
                        supplierTable.getValueAt(row, 2).toString()
                );

                phoneField.setText(
                        supplierTable.getValueAt(row, 3).toString()
                );

                emailField.setText(
                        supplierTable.getValueAt(row, 4).toString()
                );

                addressField.setText(
                        supplierTable.getValueAt(row, 5).toString()
                );
            }
        });

        // Loading the suppliers when the page opens
        loadSuppliers();
    }

    // This method gets all the suppliers from MySQL
    private void loadSuppliers() {

        // Removing the old table rows before loading them again
        tableModel.setRowCount(0);

        String sql = "SELECT * FROM suppliers";

        try (
            Connection conn =
                    DatabaseConnection.getConnection();

            Statement statement =
                    conn.createStatement();

            ResultSet results =
                    statement.executeQuery(sql)
        ) {

            // This loop reads each supplier returned by MySQL
            while (results.next()) {

                Object[] supplier = {
                    results.getInt("supplier_id"),
                    results.getString("name"),
                    results.getString("contact_person"),
                    results.getString("phone"),
                    results.getString("email"),
                    results.getString("address")
                };

                // Adding the supplier to the table
                tableModel.addRow(supplier);
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load suppliers: "
                    + e.getMessage()
            );
        }
    }

    // This method adds a new supplier
    private void addSupplier() {

        // Checking that the important fields are not empty
        if (nameField.getText().isEmpty()
                || phoneField.getText().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter the supplier name and phone number."
            );

            return;
        }

        String sql = "INSERT INTO suppliers "
                + "(name, contact_person, phone, email, address) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (
            Connection conn =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    conn.prepareStatement(sql)
        ) {

            // Putting the information into the SQL statement
            statement.setString(1, nameField.getText());
            statement.setString(2, contactField.getText());
            statement.setString(3, phoneField.getText());
            statement.setString(4, emailField.getText());
            statement.setString(5, addressField.getText());

            // Running the INSERT statement
            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Supplier added successfully."
            );

            clearFields();
            loadSuppliers();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not add supplier: "
                    + e.getMessage()
            );
        }
    }

    // This method updates the selected supplier
    private void updateSupplier() {

        // The admin must select a supplier before updating
        if (selectedSupplierId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a supplier first."
            );

            return;
        }

        String sql = "UPDATE suppliers SET "
                + "name = ?, contact_person = ?, phone = ?, "
                + "email = ?, address = ? "
                + "WHERE supplier_id = ?";

        try (
            Connection conn =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    conn.prepareStatement(sql)
        ) {

            // Putting the changed information into the statement
            statement.setString(1, nameField.getText());
            statement.setString(2, contactField.getText());
            statement.setString(3, phoneField.getText());
            statement.setString(4, emailField.getText());
            statement.setString(5, addressField.getText());

            // This tells MySQL which supplier must be updated
            statement.setInt(6, selectedSupplierId);

            // Running the UPDATE statement
            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Supplier updated successfully."
            );

            clearFields();
            loadSuppliers();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not update supplier: "
                    + e.getMessage()
            );
        }
    }

    // This method deletes the selected supplier
    private void deleteSupplier() {

        // The admin must select a supplier before deleting
        if (selectedSupplierId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a supplier first."
            );

            return;
        }

        // Asking the admin to confirm the deletion
        int answer = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this supplier?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        // Stopping if the admin selects No
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
                "DELETE FROM suppliers WHERE supplier_id = ?";

        try (
            Connection conn =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    conn.prepareStatement(sql)
        ) {

            // This tells MySQL which supplier must be deleted
            statement.setInt(1, selectedSupplierId);

            // Running the DELETE statement
            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Supplier deleted successfully."
            );

            clearFields();
            loadSuppliers();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not delete supplier.\n"
                    + "The supplier may still be linked to a medicine.\n"
                    + e.getMessage()
            );
        }
    }

    // This method clears all the fields
    private void clearFields() {

        nameField.setText("");
        contactField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressField.setText("");

        selectedSupplierId = -1;
        supplierTable.clearSelection();
    }
}
