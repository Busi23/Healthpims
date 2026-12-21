/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.healthfirstpims;
import java.awt.Color;
import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 *
 * @author busin
 */
public class Healthfirstpims {

 public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(
                    "javax.swing.plaf.nimbus.NimbusLookAndFeel"
            );

            // Using the same font throughout the application
            UIManager.put(
                    "defaultFont",
                    new Font("Segoe UI", Font.PLAIN, 14)
            );

            UIManager.put(
                    "Panel.background",
                    new Color(245, 247, 250)
            );

        } catch (Exception e) {
            System.out.println(
                    "Could not apply the application style."
            );
        }

        SwingUtilities.invokeLater(() -> {
            new LoginPage().setVisible(true);
        });
    }
}
