package com.tanmay.bank.ui;

import com.tanmay.bank.service.BankingService;
import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {
    private final BankingService service;
    private final JTextField name = new JTextField(20);
    private final JTextField email = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);

    public RegisterFrame(BankingService service) {
        this.service = service;
        setTitle("Create bank account");
        setSize(420, 300);
        setLocationRelativeTo(null);
        JPanel p = UiUtil.panel();
        p.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8); g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; p.add(new JLabel("Full name"), g);
        g.gridx = 1; p.add(name, g);
        g.gridx = 0; g.gridy++; p.add(new JLabel("Email"), g);
        g.gridx = 1; p.add(email, g);
        g.gridx = 0; g.gridy++; p.add(new JLabel("Password (8+ characters)"), g);
        g.gridx = 1; p.add(password, g);
        JButton create = UiUtil.button("Create account");
        g.gridx = 0; g.gridy++; g.gridwidth = 2; p.add(create, g);
        create.addActionListener(e -> register());
        add(p);
    }

    private void register() {
        char[] pass = password.getPassword();
        try {
            String account = service.register(name.getText(), email.getText(), pass);
            JOptionPane.showMessageDialog(this, "Account created! Your account number is: " + account);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration failed", JOptionPane.ERROR_MESSAGE);
        } finally {
            java.util.Arrays.fill(pass, '\0');
            password.setText("");
        }
    }
}
