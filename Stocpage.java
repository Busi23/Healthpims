/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.healthfirstpims;

import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class Stocpage extends JFrame {

    private DefaultTableModel tableModel;

    public Stocpage() {

        // Setting up the stock-check window
        setTitle("Medicine Stock Check");
        setSize(700, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        String[] columns = {
            "ID",
            "Medicine",
            "Type",
            "Price",
            "Available Stock"
        };

        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);

        // Cashiers are not allowed to edit the table
        table.setEnabled(false);

        add(new JScrollPane(table), BorderLayout.CENTER);

        loadStock();
    }

    // This displays medicine prices and available stock
    private void loadStock() {

        tableModel.setRowCount(0);

        String sql = "SELECT medicine_id, name, medicine_type, "
                + "price, quantity_in_stock FROM medicines";

        try (
            Connection conn = DatabaseConnection.getConnection();
            Statement statement = conn.createStatement();
            ResultSet results = statement.executeQuery(sql)
        ) {

            while (results.next()) {

                Object[] medicine = {
                    results.getInt("medicine_id"),
                    results.getString("name"),
                    results.getString("medicine_type"),
                    results.getDouble("price"),
                    results.getInt("quantity_in_stock")
                };

                tableModel.addRow(medicine);
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load stock: " + e.getMessage()
            );
        }
    }
}

