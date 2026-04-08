package ui;

import model.Expense;
import service.ExpenseService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.util.List;

public class Dashboard extends JFrame {
    private JTable expenseTable;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;
    private JComboBox<String> filterComboBox;
    private JButton addButton;
    private JButton deleteButton;
    private JButton refreshButton;

    private ExpenseService expenseService;

    public Dashboard() {
        this.expenseService = new ExpenseService();

        setTitle("Personal Expense Tracker");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 246, 250));

        Font titleFont = new Font("Segoe UI", Font.BOLD, 22);
        Font tableFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font headerFont = new Font("Segoe UI", Font.BOLD, 14);
        Color accentColor = new Color(41, 128, 185);

        // Top Panel - Total and Filter
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 246, 250));
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        totalLabel = new JLabel("Total Expenses: $0.00");
        totalLabel.setFont(titleFont);
        totalLabel.setForeground(new Color(44, 62, 80));
        topPanel.add(totalLabel, BorderLayout.WEST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.setBackground(new Color(245, 246, 250));
        JLabel filterLabel = new JLabel("Filter by Category:");
        filterLabel.setFont(tableFont);
        filterPanel.add(filterLabel);
        
        String[] filterOptions = {"All", "Food", "Transport", "Entertainment", "Utilities", "Other"};
        filterComboBox = new JComboBox<>(filterOptions);
        filterComboBox.setFont(tableFont);
        filterComboBox.setBackground(Color.WHITE);
        filterComboBox.addActionListener(e -> applyFilter());
        filterPanel.add(filterComboBox);
        topPanel.add(filterPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Center Panel - Table
        String[] columns = {"ID", "Title", "Amount", "Category", "Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        expenseTable = new JTable(tableModel);
        expenseTable.setFont(tableFont);
        expenseTable.setRowHeight(30);
        expenseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        expenseTable.setSelectionBackground(new Color(189, 195, 199));
        expenseTable.setGridColor(new Color(236, 240, 241));
        
        expenseTable.getTableHeader().setFont(headerFont);
        expenseTable.getTableHeader().setBackground(new Color(52, 73, 94));
        expenseTable.getTableHeader().setForeground(Color.WHITE);
        expenseTable.getTableHeader().setPreferredSize(new Dimension(0, 35));

        JScrollPane scrollPane = new JScrollPane(expenseTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Panel - Buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        bottomPanel.setBackground(new Color(245, 246, 250));

        addButton = createStyledButton("Add Expense", new Color(39, 174, 96));
        deleteButton = createStyledButton("Delete Selected", new Color(192, 57, 43));
        refreshButton = createStyledButton("Refresh", accentColor);

        addButton.addActionListener(e -> openAddExpenseForm());
        deleteButton.addActionListener(e -> deleteSelectedExpense());
        refreshButton.addActionListener(e -> refreshData());

        bottomPanel.add(addButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(refreshButton);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bg);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(150, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    public void refreshData() {
        filterComboBox.setSelectedIndex(0); // Reset filter to All
        loadExpensesToTable(expenseService.getAllExpenses());
    }

    private void applyFilter() {
        String category = (String) filterComboBox.getSelectedItem();
        List<Expense> filteredExpenses;
        if ("All".equals(category)) {
            filteredExpenses = expenseService.getAllExpenses();
        } else {
            filteredExpenses = expenseService.getExpensesByCategory(category);
        }
        loadExpensesToTable(filteredExpenses);
    }

    private void loadExpensesToTable(List<Expense> expenses) {
        tableModel.setRowCount(0); // Clear existing rows
        for (Expense exp : expenses) {
            Object[] row = {
                    exp.getId(),
                    exp.getTitle(),
                    exp.getAmount(),
                    exp.getCategory(),
                    exp.getDate()
            };
            tableModel.addRow(row);
        }
        updateTotalLabel(expenses);
    }

    private void updateTotalLabel(List<Expense> expenses) {
        double total = expenseService.calculateTotalExpenses(expenses);
        DecimalFormat df = new DecimalFormat("#,##0.00");
        totalLabel.setText("Total Expenses: $" + df.format(total));
    }

    private void openAddExpenseForm() {
        AddExpenseForm form = new AddExpenseForm(this, expenseService);
        form.setVisible(true);
    }

    private void deleteSelectedExpense() {
        int selectedRow = expenseTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an expense to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this expense?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = expenseService.deleteExpense(id);
            if (success) {
                JOptionPane.showMessageDialog(this, "Expense deleted successfully.");
                applyFilter(); // Refresh based on current filter
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete expense.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
