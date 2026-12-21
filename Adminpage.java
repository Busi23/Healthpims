package com.mycompany.healthfirstpims;

import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

public class Adminpage extends JFrame {

    public Adminpage() {

        setTitle("HealthFirst - Admin Dashboard");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(6, 1, 10, 10));
        //Adding admin buttons
        JLabel heading = new JLabel(
                "Administrator Dashboard", SwingConstants.CENTER);

        JButton medicinesButton = new JButton("Manage Medicines");
        JButton suppliersButton = new JButton("Manage Suppliers");
        JButton usersButton = new JButton("Manage Cashiers");
        JButton reportsButton = new JButton("View Reports");
        JButton logoutButton = new JButton("Logout");

        add(heading);
        add(medicinesButton);
        add(suppliersButton);
        add(usersButton);
        add(reportsButton);
        add(logoutButton);

        // Opening each admin page
        medicinesButton.addActionListener(e ->
                new MedicinePage().setVisible(true));

        suppliersButton.addActionListener(e ->
                new SupplierPage().setVisible(true));

        usersButton.addActionListener(e ->
                new UserPage().setVisible(true));

        reportsButton.addActionListener(e ->
                new Reports().setVisible(true));

        logoutButton.addActionListener(e -> {
            new LoginPage().setVisible(true);
            //Styling the buttons
            AppStyle.styleButton(medicinesButton);

            AppStyle.styleButton(suppliersButton);

            AppStyle.styleButton(usersButton);

            AppStyle.styleButton(reportsButton);

            AppStyle.styleButton(logoutButton);
            dispose();
        });
    }
}
