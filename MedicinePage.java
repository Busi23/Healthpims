package com.mycompany.healthfirstpims;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.Date;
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

public class MedicinePage extends JFrame {

    private JTextField nameField;
    private JTextField companyField;
    private JTextField typeField;
    private JTextField priceField;
    private JTextField quantityField;
    private JTextField reorderField;
    private JTextField expiryField;
    private JTextField supplierField;

    private JTable table;
    private DefaultTableModel tableModel;

    private int selectedMedicineId = -1;

    public MedicinePage() {

        setTitle("Manage Medicines");
        setSize(950, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Create the text fields
        nameField = new JTextField();
        companyField = new JTextField();
        typeField = new JTextField();
        priceField = new JTextField();
        quantityField = new JTextField();
        reorderField = new JTextField();
        expiryField = new JTextField();
        supplierField = new JTextField();

        // Create the input form
        JPanel formPanel = new JPanel(
                new GridLayout(8, 2, 5, 5)
        );

        formPanel.add(new JLabel("Medicine Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Company:"));
        formPanel.add(companyField);

        formPanel.add(new JLabel("Medicine Type:"));
        formPanel.add(typeField);

        formPanel.add(new JLabel("Price:"));
        formPanel.add(priceField);

        formPanel.add(new JLabel("Quantity:"));
        formPanel.add(quantityField);

        formPanel.add(new JLabel("Reorder Level:"));
        formPanel.add(reorderField);

        formPanel.add(new JLabel("Expiry Date:"));
        formPanel.add(expiryField);

        formPanel.add(new JLabel("Supplier ID:"));
        formPanel.add(supplierField);

        add(formPanel, BorderLayout.NORTH);

        // Create the table
        String[] columns = {
            "ID",
            "Name",
            "Company",
            "Type",
            "Price",
            "Quantity",
            "Reorder",
            "Expiry",
            "Supplier"
        };

        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Create the buttons
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Button actions
        addButton.addActionListener(e -> addMedicine());
        updateButton.addActionListener(e -> updateMedicine());
        deleteButton.addActionListener(e -> deleteMedicine());
        clearButton.addActionListener(e -> clearFields());
        AppStyle.styleButton(addButton);
AppStyle.styleButton(updateButton);
AppStyle.styleButton(deleteButton);
AppStyle.styleButton(clearButton);

        // Fill the fields when a table row is selected
        table.getSelectionModel().addListSelectionListener(e -> {

            int row = table.getSelectedRow();

            if (row != -1) {

                selectedMedicineId =
                        (int) table.getValueAt(row, 0);

                nameField.setText(
                        table.getValueAt(row, 1).toString()
                );

                companyField.setText(
                        table.getValueAt(row, 2).toString()
                );

                typeField.setText(
                        table.getValueAt(row, 3).toString()
                );

                priceField.setText(
                        table.getValueAt(row, 4).toString()
                );

                quantityField.setText(
                        table.getValueAt(row, 5).toString()
                );

                reorderField.setText(
                        table.getValueAt(row, 6).toString()
                );

                expiryField.setText(
                        table.getValueAt(row, 7).toString()
                );

                supplierField.setText(
                        table.getValueAt(row, 8).toString()
                );
            }
        });

        loadMedicines();
    }

    // READ: Display medicines
    private void loadMedicines() {

        tableModel.setRowCount(0);

        String sql = "SELECT * FROM medicines";

        try (
            Connection conn =
                    DatabaseConnection.getConnection();

            Statement statement =
                    conn.createStatement();

            ResultSet results =
                    statement.executeQuery(sql)
        ) {

            while (results.next()) {

                Object[] medicine = {
                    results.getInt("medicine_id"),
                    results.getString("name"),
                    results.getString("company"),
                    results.getString("medicine_type"),
                    results.getDouble("price"),
                    results.getInt("quantity_in_stock"),
                    results.getInt("reorder_level"),
                    results.getDate("expiry_date"),
                    results.getInt("supplier_id")
                };

                tableModel.addRow(medicine);
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load medicines: "
                    + e.getMessage()
            );
        }
    }

    // CREATE: Add a medicine
    private void addMedicine() {

        String sql = "INSERT INTO medicines "
                + "(name, company, medicine_type, price, "
                + "quantity_in_stock, reorder_level, "
                + "expiry_date, supplier_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (
            Connection conn =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    conn.prepareStatement(sql)
        ) {

            statement.setString(1, nameField.getText());
            statement.setString(2, companyField.getText());
            statement.setString(3, typeField.getText());
            statement.setDouble(4,
                    Double.parseDouble(priceField.getText()));
            statement.setInt(5,
                    Integer.parseInt(quantityField.getText()));
            statement.setInt(6,
                    Integer.parseInt(reorderField.getText()));
            statement.setDate(7,
                    Date.valueOf(expiryField.getText()));
            statement.setInt(8,
                    Integer.parseInt(supplierField.getText()));

            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Medicine added successfully."
            );

            clearFields();
            loadMedicines();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not add medicine: "
                    + e.getMessage()
            );
        }
    }

    // UPDATE: Change a medicine
    private void updateMedicine() {

        if (selectedMedicineId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a medicine first."
            );

            return;
        }

        String sql = "UPDATE medicines SET "
                + "name = ?, company = ?, medicine_type = ?, "
                + "price = ?, quantity_in_stock = ?, "
                + "reorder_level = ?, expiry_date = ?, "
                + "supplier_id = ? "
                + "WHERE medicine_id = ?";

        try (
            Connection conn =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    conn.prepareStatement(sql)
        ) {

            statement.setString(1, nameField.getText());
            statement.setString(2, companyField.getText());
            statement.setString(3, typeField.getText());
            statement.setDouble(4,
                    Double.parseDouble(priceField.getText()));
            statement.setInt(5,
                    Integer.parseInt(quantityField.getText()));
            statement.setInt(6,
                    Integer.parseInt(reorderField.getText()));
            statement.setDate(7,
                    Date.valueOf(expiryField.getText()));
            statement.setInt(8,
                    Integer.parseInt(supplierField.getText()));
            statement.setInt(9, selectedMedicineId);

            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Medicine updated successfully."
            );

            clearFields();
            loadMedicines();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not update medicine: "
                    + e.getMessage()
            );
        }
    }

    // DELETE: Remove a medicine
    private void deleteMedicine() {

        if (selectedMedicineId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a medicine first."
            );

            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this medicine?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
                "DELETE FROM medicines WHERE medicine_id = ?";

        try (
            Connection conn =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    conn.prepareStatement(sql)
        ) {

            statement.setInt(1, selectedMedicineId);
            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Medicine deleted successfully."
            );

            clearFields();
            loadMedicines();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not delete medicine: "
                    + e.getMessage()
            );
        }
    }

    private void clearFields() {

        nameField.setText("");
        companyField.setText("");
        typeField.setText("");
        priceField.setText("");
        quantityField.setText("");
        reorderField.setText("");
        expiryField.setText("");
        supplierField.setText("");

        selectedMedicineId = -1;
        table.clearSelection();
    }
}