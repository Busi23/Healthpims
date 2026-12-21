package com.mycompany.healthfirstpims;

import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

public class CashierPage extends JFrame {

    private final int userId;

    /**
     * @param userId
     */
    public CashierPage(int userId) {

        this.userId = userId;

        setTitle("HealthFirst - Cashier Dashboard");
        setSize(450, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 1, 10, 10));
        //Adding and labeling buttons
        JLabel heading = new JLabel(
                "Cashier Dashboard", SwingConstants.CENTER);

        JButton pointOfSaleButton = new JButton("Point of Sale");
        JButton stockButton = new JButton("Check Medicine Stock");
        JButton logoutButton = new JButton("Logout");

        add(heading);
        add(pointOfSaleButton);
        add(stockButton);
        add(logoutButton);
        //Listening to buttons

        pointOfSaleButton.addActionListener(e ->
                new POS(userId).setVisible(true));

        stockButton.addActionListener(e ->
                new Stocpage().setVisible(true));

        logoutButton.addActionListener(e -> {
            new LoginPage().setVisible(true);
           

            dispose();
        });
    }
}
