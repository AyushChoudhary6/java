package dao;

import database.DBConnection;
import model.Expense;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDAO {

    public boolean addExpense(Expense expense) {
        String sql = "INSERT INTO expenses(title, amount, category, date) VALUES(?,?,?,?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (conn != null) {
                pstmt.setString(1, expense.getTitle());
                pstmt.setDouble(2, expense.getAmount());
                pstmt.setString(3, expense.getCategory());
                pstmt.setString(4, expense.getDate());
                int rowsAffected = pstmt.executeUpdate();
                return rowsAffected > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error adding expense: " + e.getMessage());
        }
        return false;
    }

    public List<Expense> getAllExpenses() {
        String sql = "SELECT * FROM expenses";
        List<Expense> expenses = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (conn != null) {
                while (rs.next()) {
                    Expense exp = new Expense(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getDouble("amount"),
                            rs.getString("category"),
                            rs.getString("date")
                    );
                    expenses.add(exp);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all expenses: " + e.getMessage());
        }
        return expenses;
    }

    public boolean deleteExpense(int id) {
        String sql = "DELETE FROM expenses WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (conn != null) {
                pstmt.setInt(1, id);
                int rowsAffected = pstmt.executeUpdate();
                return rowsAffected > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error deleting expense: " + e.getMessage());
        }
        return false;
    }

    public List<Expense> getExpensesByCategory(String category) {
        String sql = "SELECT * FROM expenses WHERE category = ?";
        List<Expense> expenses = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (conn != null) {
                pstmt.setString(1, category);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        Expense exp = new Expense(
                                rs.getInt("id"),
                                rs.getString("title"),
                                rs.getDouble("amount"),
                                rs.getString("category"),
                                rs.getString("date")
                        );
                        expenses.add(exp);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching expenses by category: " + e.getMessage());
        }
        return expenses;
    }
}
