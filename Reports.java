/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.healthfirstpims;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class Reports extends JFrame {

    private JTable reportTable;
    private DefaultTableModel tableModel;
    private JLabel headingLabel;

    public Reports() {

        // Setting up the report window
        setTitle("HealthFirst Reports");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        headingLabel = new JLabel(
                "Select a Report",
                SwingConstants.CENTER
        );

        add(headingLabel, BorderLayout.NORTH);

        // Creating the report table
        tableModel = new DefaultTableModel();
        reportTable = new JTable(tableModel);

        add(
                new JScrollPane(reportTable),
                BorderLayout.CENTER
        );

        // Creating the four report buttons
        JButton salesButton =
                new JButton("Sales Report");

        JButton itemButton =
                new JButton("Item-Wise Report");

        JButton lowStockButton =
                new JButton("Low Stock Report");

        JButton expiryButton =
                new JButton("Expiry Report");

        JPanel buttonPanel = new JPanel(
                new GridLayout(1, 4, 5, 5)
        );

        buttonPanel.add(salesButton);
        buttonPanel.add(itemButton);
        buttonPanel.add(lowStockButton);
        buttonPanel.add(expiryButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Telling each button which report to open
        salesButton.addActionListener(e -> showSalesReport());
        itemButton.addActionListener(e -> showItemReport());
        lowStockButton.addActionListener(e -> showLowStockReport());
        expiryButton.addActionListener(e -> showExpiryReport());
    }

    // This clears the previous report
    private void clearReport(String[] columns) {

        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);
        tableModel.setColumnIdentifiers(columns);
    }

    // This displays all completed sales
    private void showSalesReport() {

        headingLabel.setText("Sales Report");

        String[] columns = {
            "Sale ID",
            "Date",
            "Cashier",
            "Total Amount"
        };

        clearReport(columns);

        String sql = "SELECT sales.sale_id, sales.sale_date, "
                + "users.full_name, sales.total_amount "
                + "FROM sales "
                + "JOIN users ON sales.user_id = users.user_id "
                + "ORDER BY sales.sale_date DESC";

        try (
            Connection conn = DatabaseConnection.getConnection();
            Statement statement = conn.createStatement();
            ResultSet results = statement.executeQuery(sql)
        ) {

            while (results.next()) {

                Object[] sale = {
                    results.getInt("sale_id"),
                    results.getTimestamp("sale_date"),
                    results.getString("full_name"),
                    results.getDouble("total_amount")
                };

                tableModel.addRow(sale);
            }

        } catch (Exception e) {

            showError(e);
        }
    }

    // This displays how many of each medicine were sold
    private void showItemReport() {

        headingLabel.setText("Item-Wise Sales Report");

        String[] columns = {
            "Medicine",
            "Quantity Sold",
            "Sales Amount"
        };

        clearReport(columns);

        String sql = "SELECT medicines.name, "
                + "SUM(sale_items.quantity_sold) AS total_quantity, "
                + "SUM(sale_items.quantity_sold * "
                + "sale_items.price_at_sale) AS sales_amount "
                + "FROM sale_items "
                + "JOIN medicines ON sale_items.medicine_id "
                + "= medicines.medicine_id "
                + "GROUP BY medicines.medicine_id, medicines.name "
                + "ORDER BY total_quantity DESC";

        try (
            Connection conn = DatabaseConnection.getConnection();
            Statement statement = conn.createStatement();
            ResultSet results = statement.executeQuery(sql)
        ) {

            while (results.next()) {

                Object[] item = {
                    results.getString("name"),
                    results.getInt("total_quantity"),
                    results.getDouble("sales_amount")
                };

                tableModel.addRow(item);
            }

        } catch (Exception e) {

            showError(e);
        }
    }

    // This displays medicines that need to be reordered
    private void showLowStockReport() {

        headingLabel.setText("Low Stock Report");

        String[] columns = {
            "Medicine ID",
            "Medicine",
            "Current Stock",
            "Reorder Level"
        };

        clearReport(columns);

        String sql = "SELECT medicine_id, name, "
                + "quantity_in_stock, reorder_level "
                + "FROM medicines "
                + "WHERE quantity_in_stock <= reorder_level "
                + "ORDER BY quantity_in_stock";

        try (
            Connection conn = DatabaseConnection.getConnection();
            Statement statement = conn.createStatement();
            ResultSet results = statement.executeQuery(sql)
        ) {

            while (results.next()) {

                Object[] medicine = {
                    results.getInt("medicine_id"),
                    results.getString("name"),
                    results.getInt("quantity_in_stock"),
                    results.getInt("reorder_level")
                };

                tableModel.addRow(medicine);
            }

        } catch (Exception e) {

            showError(e);
        }
    }

    // This displays medicines expiring within the next month
    private void showExpiryReport() {

        headingLabel.setText(
                "Medicines Expiring Within One Month"
        );

        String[] columns = {
            "Medicine ID",
            "Medicine",
            "Expiry Date",
            "Quantity"
        };

        clearReport(columns);

        String sql = "SELECT medicine_id, name, "
                + "expiry_date, quantity_in_stock "
                + "FROM medicines "
                + "WHERE expiry_date BETWEEN CURDATE() "
                + "AND DATE_ADD(CURDATE(), INTERVAL 1 MONTH) "
                + "ORDER BY expiry_date";

        try (
            Connection conn = DatabaseConnection.getConnection();
            Statement statement = conn.createStatement();
            ResultSet results = statement.executeQuery(sql)
        ) {

            while (results.next()) {

                Object[] medicine = {
                    results.getInt("medicine_id"),
                    results.getString("name"),
                    results.getDate("expiry_date"),
                    results.getInt("quantity_in_stock")
                };

                tableModel.addRow(medicine);
            }

        } catch (Exception e) {

            showError(e);
        }
    }

    // This displays database errors
    private void showError(Exception e) {

        JOptionPane.showMessageDialog(
                this,
                "Could not load the report: " + e.getMessage()
        );
    }
}
