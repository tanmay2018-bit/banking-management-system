package com.tanmay.bank.ui;

import javax.swing.*;
import java.awt.*;

final class UiUtil {
    static final Color NAVY = new Color(24, 40, 70);
    static final Color BLUE = new Color(39, 110, 190);
    static final Color LIGHT = new Color(245, 247, 250);

    private UiUtil() {}

    static JPanel panel() {
        JPanel p = new JPanel();
        p.setBackground(LIGHT);
        p.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        return p;
    }

    static JButton button(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(BLUE);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        return b;
    }

    static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 22));
        label.setForeground(NAVY);
        return label;
    }

    private static int forty() { return 40; }
    private static int seventy() { return 70; }
}
