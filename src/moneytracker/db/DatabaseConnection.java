package moneytracker.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import moneytracker.exception.DatabaseException;
import moneytracker.model.User;
import moneytracker.model.Transaction;
import moneytracker.model.IncomeTransaction;
import moneytracker.model.ExpenseTransaction;

public class DatabaseConnection {
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/money_tracker_db?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
        }
    }

    public static Connection getServerConnection() throws SQLException {
        return DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASSWORD);
    }

    public static void initializeDatabase() throws DatabaseException {
        try (Connection conn = getServerConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS money_tracker_db");
            
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create database 'money_tracker_db'", e);
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Create users table
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users ("
                    + "id INT PRIMARY KEY AUTO_INCREMENT, "
                    + "username VARCHAR(50) UNIQUE NOT NULL, "
                    + "password VARCHAR(255) NOT NULL, "
                    + "full_name VARCHAR(100) NOT NULL"
                    + ")";
            stmt.executeUpdate(createUsersTable);

            // Create transactions table
            String createTransactionsTable = "CREATE TABLE IF NOT EXISTS transactions ("
                    + "id INT PRIMARY KEY AUTO_INCREMENT, "
                    + "user_id INT NOT NULL, "
                    + "type VARCHAR(10) NOT NULL, "
                    + "amount DOUBLE NOT NULL, "
                    + "category VARCHAR(50) NOT NULL, "
                    + "description VARCHAR(255), "
                    + "transaction_date DATE NOT NULL, "
                    + "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE"
                    + ")";
            stmt.executeUpdate(createTransactionsTable);

        } catch (SQLException e) {
            throw new DatabaseException("Failed to initialize database tables", e);
        }
    }

    public static boolean registerUser(String username, String password, String fullName) throws DatabaseException {
        String sql = "INSERT INTO users (username, password, full_name) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password); // In production, hash this. Simple for now.
            pstmt.setString(3, fullName);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // Duplicate entry error code in MySQL
                throw new DatabaseException("Username '" + username + "' is already taken.");
            }
            throw new DatabaseException("Registration failed due to database error.", e);
        }
    }

    public static User loginUser(String username, String password) throws DatabaseException {
        String sql = "SELECT id, username, password, full_name FROM users WHERE username = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("full_name")
                    );
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Login failed due to database error.", e);
        }
        return null;
    }

    public static void addTransaction(Transaction t) throws DatabaseException {
        String sql = "INSERT INTO transactions (user_id, type, amount, category, description, transaction_date) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, t.getUserId());
            pstmt.setString(2, t.getType());
            pstmt.setDouble(3, t.getAmount());
            pstmt.setString(4, t.getCategory());
            pstmt.setString(5, t.getDescription());
            pstmt.setDate(6, new java.sql.Date(t.getDate().getTime()));
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to add transaction.", e);
        }
    }

    public static List<Transaction> getTransactions(int userId, int limit, int offset) throws DatabaseException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT id, type, amount, category, description, transaction_date FROM transactions "
                   + "WHERE user_id = ? ORDER BY transaction_date DESC, id DESC LIMIT ? OFFSET ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, limit);
            pstmt.setInt(3, offset);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String type = rs.getString("type");
                    double amount = rs.getDouble("amount");
                    String category = rs.getString("category");
                    String description = rs.getString("description");
                    java.util.Date date = new java.util.Date(rs.getDate("transaction_date").getTime());
                    
                    if ("INCOME".equals(type)) {
                        list.add(new IncomeTransaction(id, userId, amount, category, description, date));
                    } else {
                        list.add(new ExpenseTransaction(id, userId, amount, category, description, date));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve transactions.", e);
        }
        return list;
    }

    public static int getTransactionCount(int userId) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM transactions WHERE user_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count transactions.", e);
        }
        return 0;
    }

    public static double[] getBalanceSummary(int userId) throws DatabaseException {
        double totalIncome = 0;
        double totalExpense = 0;
        String sql = "SELECT type, SUM(amount) FROM transactions WHERE user_id = ? GROUP BY type";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String type = rs.getString(1);
                    double sum = rs.getDouble(2);
                    if ("INCOME".equals(type)) {
                        totalIncome = sum;
                    } else if ("EXPENSE".equals(type)) {
                        totalExpense = sum;
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to get balance summary.", e);
        }
        
        double balance = totalIncome - totalExpense;
        return new double[] { balance, totalIncome, totalExpense };
    }

    public static Map<String, Double> getCategoryBreakdown(int userId, String typeFilter) throws DatabaseException {
        Map<String, Double> map = new HashMap<>();
        String sql = "SELECT category, SUM(amount) FROM transactions WHERE user_id = ? AND type = ? GROUP BY category";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            pstmt.setString(2, typeFilter);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString(1), rs.getDouble(2));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to get category breakdown.", e);
        }
        return map;
    }
}
