package com.tanmay.bank.ui;

import com.tanmay.bank.model.Customer;
import com.tanmay.bank.service.BankingService;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final BankingService service = new BankingService();
    private final JTextField email = new JTextField(22);
    private final JPasswordField password = new JPasswordField(22);

    public LoginFrame() {
        setTitle("Tanmay Bank | Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(440, 340);
        setLocationRelativeTo(null);
        JPanel panel = UiUtil.panel();
        panel.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        panel.add(UiUtil.heading("Welcome to Tanmay Bank"), g);
        g.gridwidth = 1; g.gridy++;
        panel.add(new JLabel("Email"), g); g.gridx = 1; panel.add(email, g);
        g.gridx = 0; g.gridy++; panel.add(new JLabel("Password"), g);
        g.gridx = 1; panel.add(password, g);
        JButton login = UiUtil.button("Login");
        JButton register = new JButton("Create account");
        g.gridx = 0; g.gridy++; panel.add(login, g);
        g.gridx = 1; panel.add(register, g);
        login.addActionListener(e -> login());
        register.addActionListener(e -> new RegisterFrame(service).setVisible(true));
        add(panel);
    }

    private void login() {
        char[] pass = password.getPassword();
        try {
            Customer customer = service.login(email.getText(), pass);
            dispose();
            new DashboardFrame(customer, service).setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login failed", JOptionPane.ERROR_MESSAGE);
        } finally {
            java.util.Arrays.fill(pass, '\0');
            password.setText("");
        }
    }
}
