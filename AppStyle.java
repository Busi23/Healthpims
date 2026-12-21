/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.healthfirstpims;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.table.JTableHeader;

public class AppStyle {

    public static final Color DARK_BLUE =
            new Color(31, 58, 95);

    public static final Color TEAL =
            new Color(42, 157, 143);

    public static final Color RED =
            new Color(204, 70, 70);

    public static final Color BACKGROUND =
            new Color(245, 247, 250);

    public static void styleButton(JButton button) {

        button.setBackground(TEAL);
        button.setForeground(Color.WHITE);

        button.setFont(
                new Font("Segoe UI", Font.BOLD, 14)
        );

        button.setFocusPainted(false);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }

    public static void styleDeleteButton(JButton button) {

        styleButton(button);
        button.setBackground(RED);
    }

    public static void styleTable(JTable table) {

        table.setRowHeight(28);

        table.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        table.setSelectionBackground(
                new Color(204, 235, 230)
        );

        table.setSelectionForeground(Color.BLACK);
        table.setGridColor(new Color(225, 225, 225));

        JTableHeader header = table.getTableHeader();

        header.setBackground(DARK_BLUE);
        header.setForeground(Color.WHITE);

        header.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );
    }
}