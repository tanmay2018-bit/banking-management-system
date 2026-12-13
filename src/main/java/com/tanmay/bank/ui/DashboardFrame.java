package com.tanmay.bank.ui;

import com.tanmay.bank.model.Account;
import com.tanmay.bank.model.Customer;
import com.tanmay.bank.model.TransactionRecord;
import com.tanmay.bank.service.BankingService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class DashboardFrame extends JFrame {
    private final Customer customer;
    private final BankingService service;
    private final JLabel balanceLabel = new JLabel();
    private final JLabel accountLabel = new JLabel();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Date & time", "Type", "Amount", "Description"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public DashboardFrame(Customer customer, BankingService service) {
        this.customer = customer;
        this.service = service;
        setTitle("Tanmay Bank | Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(850, 560);
        setLocationRelativeTo(null);
        buildUi();
        refresh();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(UiUtil.LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(UiUtil.heading("Hello, " + customer.getFullName()), BorderLayout.WEST);
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        top.add(logout, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(8, 12));
        center.setOpaque(false);
        JPanel summary = new JPanel(new GridLayout(2, 1, 4, 4));
        summary.setBackground(Color.WHITE);
        summary.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 232)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        balanceLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        accountLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        summary.add(balanceLabel); summary.add(accountLabel);
        center.add(summary, BorderLayout.NORTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.setOpaque(false);
        JButton deposit = UiUtil.button("Deposit");
        JButton withdraw = UiUtil.button("Withdraw");
        JButton transfer = UiUtil.button("Transfer");
        JButton refresh = new JButton("Refresh");
        actions.add(deposit); actions.add(withdraw); actions.add(transfer); actions.add(refresh);
        deposit.addActionListener(e -> amountAction("Deposit", true));
        withdraw.addActionListener(e -> amountAction("Withdraw", false));
        transfer.addActionListener(e -> transferAction());
        refresh.addActionListener(e -> refresh());

        JTable table = new JTable(tableModel);
        table.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(table);
        JPanel history = new JPanel(new BorderLayout(4, 4));
        history.setOpaque(false);
        history.add(new JLabel("Recent transactions"), BorderLayout.NORTH);
        history.add(scroll, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(8, 8));
        body.setOpaque(false);
        body.add(actions, BorderLayout.NORTH);
        body.add(history, BorderLayout.CENTER);
        center.add(body, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);
        setContentPane(root);
    }

    private BigDecimal askAmount(String title) {
        String input = JOptionPane.showInputDialog(this, "Enter amount (e.g. 250.00):", title,
                JOptionPane.QUESTION_MESSAGE);
        if (input == null) return null;
        try { return new BigDecimal(input.trim()); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Enter a valid numeric amount."); }
    }

    private void amountAction(String title, boolean deposit) {
        try {
            BigDecimal amount = askAmount(title);
            if (amount == null) return;
            if (deposit) service.deposit(customer.getId(), amount);
            else service.withdraw(customer.getId(), amount);
            JOptionPane.showMessageDialog(this, title + " successful.");
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), title + " failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void transferAction() {
        JTextField account = new JTextField();
        JTextField amount = new JTextField();
        Object[] fields = {"Recipient account number:", account, "Amount:", amount};
        if (JOptionPane.showConfirmDialog(this, fields, "Transfer funds",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            service.transfer(customer.getId(), account.getText(), new BigDecimal(amount.getText().trim()));
            JOptionPane.showMessageDialog(this, "Transfer successful.");
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Transfer failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refresh() {
        try {
            Account account = service.getAccount(customer.getId());
            NumberFormat currency = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
            balanceLabel.setText("Available balance: " + currency.format(account.getBalance()));
            accountLabel.setText("Account number: " + account.getAccountNumber());
            tableModel.setRowCount(0);
            for (TransactionRecord tx : service.getTransactions(customer.getId())) {
                tableModel.addRow(new Object[]{tx.getCreatedAt().toString(), tx.getType(),
                        currency.format(tx.getAmount()), tx.getDescription()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Could not load account", JOptionPane.ERROR_MESSAGE);
        }
    }
}
