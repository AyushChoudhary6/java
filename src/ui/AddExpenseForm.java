package ui;

import service.ExpenseService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;

public class AddExpenseForm extends JFrame {
    private JTextField titleField;
    private JTextField amountField;
    private JComboBox<String> categoryComboBox;
    private JTextField dateField;
    private JButton submitButton;
    private JButton cancelButton;

    private ExpenseService expenseService;
    private Dashboard parentDashboard;

    public AddExpenseForm(Dashboard parentDashboard, ExpenseService expenseService) {
        this.parentDashboard = parentDashboard;
        this.expenseService = expenseService;

        setTitle("Add New Expense");
        setSize(400, 300);
        setLocationRelativeTo(parentDashboard);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        initComponents();
    }

    private void initComponents() {
        getContentPane().setBackground(new Color(245, 246, 250));
        setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 15));
        panel.setBackground(new Color(245, 246, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);

        // Title
        JLabel titleLabel = new JLabel("Title:");
        titleLabel.setFont(labelFont);
        panel.add(titleLabel);
        titleField = new JTextField();
        titleField.setFont(fieldFont);
        panel.add(titleField);

        // Amount
        JLabel amountLabel = new JLabel("Amount:");
        amountLabel.setFont(labelFont);
        panel.add(amountLabel);
        amountField = new JTextField();
        amountField.setFont(fieldFont);
        panel.add(amountField);

        // Category
        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setFont(labelFont);
        panel.add(categoryLabel);
        String[] categories = {"Food", "Transport", "Entertainment", "Utilities", "Other"};
        categoryComboBox = new JComboBox<>(categories);
        categoryComboBox.setFont(fieldFont);
        categoryComboBox.setBackground(Color.WHITE);
        panel.add(categoryComboBox);

        // Date
        JLabel dateLabel = new JLabel("Date (yyyy-MM-dd):");
        dateLabel.setFont(labelFont);
        panel.add(dateLabel);
        dateField = new JTextField();
        dateField.setFont(fieldFont);
        dateField.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        panel.add(dateField);

        // Buttons
        submitButton = createStyledButton("Save", new Color(39, 174, 96));
        cancelButton = createStyledButton("Cancel", new Color(149, 165, 166));

        submitButton.addActionListener(e -> saveExpense());
        cancelButton.addActionListener(e -> dispose()); // Close window

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(245, 246, 250));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);

        add(panel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bg);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(120, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void saveExpense() {
        String title = titleField.getText().trim();
        String amountStr = amountField.getText().trim();
        String category = (String) categoryComboBox.getSelectedItem();
        String date = dateField.getText().trim();

        if (title.isEmpty() || amountStr.isEmpty() || date.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be greater than zero.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = expenseService.addExpense(title, amount, category, date);
            if (success) {
                JOptionPane.showMessageDialog(this, "Expense added successfully!");
                parentDashboard.refreshData();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add expense to database.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid amount format. Please enter a valid number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
