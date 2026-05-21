package com.finance.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    private final DataSource dataSource;

    @Autowired
    public DatabaseInitializer(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) throws Exception {
        try (Connection conn = dataSource.getConnection();
                Statement stmt = conn.createStatement()) {

            boolean isMySQL = isMySQL(conn);
            String primaryKeyType = isMySQL ? "INT AUTO_INCREMENT PRIMARY KEY" : "INTEGER PRIMARY KEY AUTOINCREMENT";

            // Users Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                    "user_id " + primaryKeyType + ", " +
                    "name VARCHAR(100), " +
                    "email VARCHAR(100) UNIQUE, " +
                    "password VARCHAR(100), " +
                    "mobile VARCHAR(20), " +
                    "dob DATE)");
                    
            // Alter Users table to add dob column if it does not exist (for backward compatibility)
            try {
                stmt.executeUpdate("ALTER TABLE users ADD COLUMN dob DATE");
            } catch (SQLException e) {
                // Ignore exception if column already exists
            }

            // Income Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS income (" +
                    "income_id " + primaryKeyType + ", " +
                    "user_id INT, " +
                    "date DATE, " +
                    "amount DOUBLE, " +
                    "description VARCHAR(255), " +
                    "source VARCHAR(100), " +
                    "income_type VARCHAR(50), " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id))");

            // Expenses Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS expenses (" +
                    "expense_id " + primaryKeyType + ", " +
                    "user_id INT, " +
                    "date DATE, " +
                    "amount DOUBLE, " +
                    "description VARCHAR(255), " +
                    "category VARCHAR(50), " +
                    "payment_mode VARCHAR(50), " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id))");

            // Budget Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS budget (" +
                    "budget_id " + primaryKeyType + ", " +
                    "user_id INT, " +
                    "category VARCHAR(50), " +
                    "limit_amount DOUBLE, " +
                    "month INT, " +
                    "year INT, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id))");

            // Investment Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS investment (" +
                    "investment_id " + primaryKeyType + ", " +
                    "user_id INT, " +
                    "type VARCHAR(50), " +
                    "amount DOUBLE, " +
                    "start_date DATE, " +
                    "risk_level VARCHAR(20), " +
                    "expected_return_rate DOUBLE, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id))");

            // Financial Goals Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS financial_goals (" +
                    "goal_id " + primaryKeyType + ", " +
                    "user_id INT, " +
                    "goal_name VARCHAR(100), " +
                    "target_amount DOUBLE, " +
                    "current_amount DOUBLE DEFAULT 0.0, " +
                    "target_date DATE, " +
                    "status VARCHAR(50) DEFAULT 'IN_PROGRESS', " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id))");

            // Insights Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS insights (" +
                    "insight_id " + primaryKeyType + ", " +
                    "user_id INT, " +
                    "insight_type VARCHAR(50), " +
                    "message TEXT, " +
                    "action_item VARCHAR(255), " +
                    "date_generated DATE, " +
                    "is_read BOOLEAN DEFAULT FALSE, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id))");
                    
            // Accounts Table        
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS accounts (" +
                    "account_id " + primaryKeyType + ", " +
                    "user_id INT, " +
                    "account_name VARCHAR(100), " +
                    "account_type VARCHAR(50), " +
                    "balance DOUBLE DEFAULT 0.0, " +
                    "currency VARCHAR(10), " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id))");

            // Categories Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS categories (" +
                    "category_id " + primaryKeyType + ", " +
                    "user_id INT, " +
                    "name VARCHAR(100), " +
                    "type VARCHAR(20), " +
                    "parent_category_id INT, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id), " +
                    "FOREIGN KEY (parent_category_id) REFERENCES categories(category_id))");

            // Payees Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS payees (" +
                    "payee_id " + primaryKeyType + ", " +
                    "user_id INT, " +
                    "name VARCHAR(100), " +
                    "notes TEXT, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id))");

            // Assets Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS assets (" +
                    "asset_id " + primaryKeyType + ", " +
                    "user_id INT, " +
                    "asset_name VARCHAR(100), " +
                    "asset_type VARCHAR(50), " +
                    "value DOUBLE, " +
                    "change_rate DOUBLE DEFAULT 0.0, " +
                    "purchase_date DATE, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id))");

            // Scheduled Transactions
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS scheduled_transactions (" +
                    "schedule_id " + primaryKeyType + ", " +
                    "user_id INT, " +
                    "account_id INT, " +
                    "payee_id INT, " +
                    "category_id INT, " +
                    "amount DOUBLE, " +
                    "type VARCHAR(20), " +
                    "frequency VARCHAR(50), " +
                    "next_due_date DATE, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id), " +
                    "FOREIGN KEY (account_id) REFERENCES accounts(account_id), " +
                    "FOREIGN KEY (payee_id) REFERENCES payees(payee_id), " +
                    "FOREIGN KEY (category_id) REFERENCES categories(category_id))");

            // Attachments
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS attachments (" +
                    "attachment_id " + primaryKeyType + ", " +
                    "user_id INT, " +
                    "ref_type VARCHAR(50), " +
                    "ref_id INT, " +
                    "file_path TEXT, " +
                    "file_name VARCHAR(255), " +
                    "upload_date DATE, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id))");

            // MMEX Transactions
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS mmex_transactions (" +
                    "transaction_id " + primaryKeyType + ", " +
                    "user_id INT, " +
                    "account_id INT, " +
                    "payee_id INT, " +
                    "category_id INT, " +
                    "date DATE, " +
                    "amount DOUBLE, " +
                    "type VARCHAR(20), " +
                    "status VARCHAR(20), " +
                    "notes TEXT, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id), " +
                    "FOREIGN KEY (account_id) REFERENCES accounts(account_id), " +
                    "FOREIGN KEY (payee_id) REFERENCES payees(payee_id), " +
                    "FOREIGN KEY (category_id) REFERENCES categories(category_id))");

            System.out.println("Database tables checked/created successfully.");

        } catch (SQLException e) {
            System.err.println("Database Setup Error: " + e.getMessage());
        }
    }

    private boolean isMySQL(Connection conn) {
        try {
            return conn.getMetaData().getURL().contains("mysql");
        } catch (SQLException e) {
            return false;
        }
    }
}
