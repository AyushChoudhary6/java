package service;

import dao.ExpenseDAO;
import model.Expense;

import java.util.List;

public class ExpenseService {
    private ExpenseDAO expenseDAO;

    public ExpenseService() {
        this.expenseDAO = new ExpenseDAO();
    }

    public boolean addExpense(String title, double amount, String category, String date) {
        if (title == null || title.trim().isEmpty() || amount <= 0 || category == null || date == null) {
            return false;
        }
        Expense expense = new Expense(0, title, amount, category, date);
        return expenseDAO.addExpense(expense);
    }

    public List<Expense> getAllExpenses() {
        return expenseDAO.getAllExpenses();
    }

    public boolean deleteExpense(int id) {
        if (id <= 0) return false;
        return expenseDAO.deleteExpense(id);
    }

    public List<Expense> getExpensesByCategory(String category) {
        if (category == null || category.trim().isEmpty() || category.equalsIgnoreCase("All")) {
            return getAllExpenses();
        }
        return expenseDAO.getExpensesByCategory(category);
    }

    public double calculateTotalExpenses(List<Expense> expenses) {
        double total = 0.0;
        for (Expense expense : expenses) {
            total += expense.getAmount();
        }
        return total;
    }
}
