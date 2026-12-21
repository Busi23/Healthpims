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
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class POS extends JFrame {

    // The cashier who is currently using the system
    private int userId;

    // The table that shows available medicines
    private JTable medicineTable;
    private DefaultTableModel medicineModel;

    // The table that shows medicines in the cart
    private JTable cartTable;
    private DefaultTableModel cartModel;

    private JSpinner quantitySpinner;
    private JLabel totalLabel;

    public POS(int userId) {

        this.userId = userId;

        // Setting up the POS window
        setTitle("HealthFirst Point of Sale");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Creating the medicine table
        String[] medicineColumns = {
            "ID", "Medicine", "Price", "Stock"
        };

        medicineModel =
                new DefaultTableModel(medicineColumns, 0);

        medicineTable = new JTable(medicineModel);

        // Creating the cart table
        String[] cartColumns = {
            "ID", "Medicine", "Price", "Quantity", "Subtotal"
        };

        cartModel =
                new DefaultTableModel(cartColumns, 0);

        cartTable = new JTable(cartModel);

        // Showing both tables next to each other
        JPanel tablePanel = new JPanel(
                new GridLayout(1, 2, 10, 10)
        );

        tablePanel.add(
                new JScrollPane(medicineTable)
        );

        tablePanel.add(
                new JScrollPane(cartTable)
        );

        add(tablePanel, BorderLayout.CENTER);

        // The cashier chooses the quantity here
        quantitySpinner = new JSpinner(
                new SpinnerNumberModel(1, 1, 100, 1)
        );

        JButton addButton =
                new JButton("Add to Cart");

        JButton removeButton =
                new JButton("Remove from Cart");

        JButton checkoutButton =
                new JButton("Checkout");

        JButton refreshButton =
                new JButton("Refresh Medicines");

        totalLabel = new JLabel("Total: R0.00");

        JPanel bottomPanel = new JPanel();

        bottomPanel.add(new JLabel("Quantity:"));
        bottomPanel.add(quantitySpinner);
        bottomPanel.add(addButton);
        bottomPanel.add(removeButton);
        bottomPanel.add(refreshButton);
        bottomPanel.add(totalLabel);
        bottomPanel.add(checkoutButton);

        add(bottomPanel, BorderLayout.SOUTH);

        // Telling each button what to do
        addButton.addActionListener(e -> addToCart());
        removeButton.addActionListener(e -> removeFromCart());
        refreshButton.addActionListener(e -> loadMedicines());
        checkoutButton.addActionListener(e -> checkout());

        // Loading the medicine information
        loadMedicines();
    }

    // This loads medicines that still have stock
    private void loadMedicines() {

        medicineModel.setRowCount(0);

        String sql = "SELECT medicine_id, name, price, "
                + "quantity_in_stock FROM medicines "
                + "WHERE quantity_in_stock > 0";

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
                    results.getDouble("price"),
                    results.getInt("quantity_in_stock")
                };

                medicineModel.addRow(medicine);
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load medicines: "
                    + e.getMessage()
            );
        }
    }

    // This adds the selected medicine to the cart
    private void addToCart() {

        int row = medicineTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a medicine."
            );

            return;
        }

        int medicineId =
                Integer.parseInt(
                        medicineTable.getValueAt(row, 0).toString()
                );

        String medicineName =
                medicineTable.getValueAt(row, 1).toString();

        double price =
                Double.parseDouble(
                        medicineTable.getValueAt(row, 2).toString()
                );

        int stock =
                Integer.parseInt(
                        medicineTable.getValueAt(row, 3).toString()
                );

        int quantity =
                (int) quantitySpinner.getValue();

        if (quantity > stock) {

            JOptionPane.showMessageDialog(
                    this,
                    "There is not enough stock."
            );

            return;
        }

        double subtotal = price * quantity;

        Object[] cartItem = {
            medicineId,
            medicineName,
            price,
            quantity,
            subtotal
        };

        cartModel.addRow(cartItem);

        calculateTotal();
    }

    // This removes a selected medicine from the cart
    private void removeFromCart() {

        int row = cartTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item from the cart."
            );

            return;
        }

        cartModel.removeRow(row);
        calculateTotal();
    }

    // This calculates the total of everything in the cart
    private double calculateTotal() {

        double total = 0;

        for (int row = 0;
                row < cartModel.getRowCount();
                row++) {

            total += Double.parseDouble(
                    cartModel.getValueAt(row, 4).toString()
            );
        }

        totalLabel.setText(
                String.format("Total: R%.2f", total)
        );

        return total;
    }

    // This saves the sale and reduces the medicine stock
    private void checkout() {

        if (cartModel.getRowCount() == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "The cart is empty."
            );

            return;
        }

        double total = calculateTotal();
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();

            /*
             * Auto commit is switched off because all parts
             * of the sale must be saved together.
             */
            conn.setAutoCommit(false);

            String saleSql =
                    "INSERT INTO sales "
                    + "(total_amount, user_id) "
                    + "VALUES (?, ?)";

            PreparedStatement saleStatement =
                    conn.prepareStatement(
                            saleSql,
                            Statement.RETURN_GENERATED_KEYS
                    );

            saleStatement.setDouble(1, total);
            saleStatement.setInt(2, userId);
            saleStatement.executeUpdate();

            // Getting the ID created for this sale
            ResultSet generatedKeys =
                    saleStatement.getGeneratedKeys();

            generatedKeys.next();

            int saleId = generatedKeys.getInt(1);

            String itemSql =
                    "INSERT INTO sale_items "
                    + "(sale_id, medicine_id, "
                    + "quantity_sold, price_at_sale) "
                    + "VALUES (?, ?, ?, ?)";

            String stockSql =
                    "UPDATE medicines "
                    + "SET quantity_in_stock = "
                    + "quantity_in_stock - ? "
                    + "WHERE medicine_id = ? "
                    + "AND quantity_in_stock >= ?";

            // Saving every item in the cart
            for (int row = 0;
                    row < cartModel.getRowCount();
                    row++) {

                int medicineId =
                        Integer.parseInt(
                                cartModel
                                        .getValueAt(row, 0)
                                        .toString()
                        );

                double price =
                        Double.parseDouble(
                                cartModel
                                        .getValueAt(row, 2)
                                        .toString()
                        );

                int quantity =
                        Integer.parseInt(
                                cartModel
                                        .getValueAt(row, 3)
                                        .toString()
                        );

                PreparedStatement itemStatement =
                        conn.prepareStatement(itemSql);

                itemStatement.setInt(1, saleId);
                itemStatement.setInt(2, medicineId);
                itemStatement.setInt(3, quantity);
                itemStatement.setDouble(4, price);

                itemStatement.executeUpdate();
                itemStatement.close();

                PreparedStatement stockStatement =
                        conn.prepareStatement(stockSql);

                stockStatement.setInt(1, quantity);
                stockStatement.setInt(2, medicineId);
                stockStatement.setInt(3, quantity);

                int changedRows =
                        stockStatement.executeUpdate();

                stockStatement.close();

                // Stopping the sale if the stock is no longer enough
                if (changedRows == 0) {

                    throw new SQLException(
                            "There is not enough stock "
                            + "for one of the medicines."
                    );
                }
            }

            // Saving all parts of the transaction
            conn.commit();

            showBill(saleId, total);

            cartModel.setRowCount(0);
            calculateTotal();
            loadMedicines();

            generatedKeys.close();
            saleStatement.close();

        } catch (Exception e) {

            // Undoing the sale if something went wrong
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException error) {
                System.out.println(error.getMessage());
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Sale failed: " + e.getMessage()
            );

        } finally {

            // Closing the database connection
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // This creates and displays the customer's bill
    private void showBill(int saleId, double total) {

        StringBuilder bill = new StringBuilder();

        bill.append("HEALTHFIRST PHARMACY\n");
        bill.append("------------------------------\n");
        bill.append("Sale Number: ").append(saleId).append("\n");
        bill.append("------------------------------\n");

        for (int row = 0;
                row < cartModel.getRowCount();
                row++) {

            String name =
                    cartModel.getValueAt(row, 1).toString();

            String quantity =
                    cartModel.getValueAt(row, 3).toString();

            double subtotal =
                    Double.parseDouble(
                            cartModel.getValueAt(row, 4).toString()
                    );

            bill.append(name)
                    .append(" x ")
                    .append(quantity)
                    .append(" = R")
                    .append(String.format("%.2f", subtotal))
                    .append("\n");
        }

        bill.append("------------------------------\n");
        bill.append(
                String.format("TOTAL: R%.2f", total)
        );

        JTextArea billArea = new JTextArea(
                bill.toString(),
                15,
                30
        );

        billArea.setEditable(false);

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(billArea),
                "Customer Bill",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}