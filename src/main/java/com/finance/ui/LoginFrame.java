package com.finance.ui;

import com.finance.dao.UserDAO;
import com.finance.model.User;
import com.finance.service.GoogleAuthService;
import com.google.api.services.oauth2.model.Userinfo;
import com.formdev.flatlaf.FlatClientProperties;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;

@org.springframework.stereotype.Component
public class LoginFrame extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton googleButton;
    private final UserDAO userDAO;
    private final GoogleAuthService googleAuthService;
    private JPanel mainPanel;

    @org.springframework.beans.factory.annotation.Autowired
    public LoginFrame(UserDAO userDAO, GoogleAuthService googleAuthService) {
        this.userDAO = userDAO;
        this.googleAuthService = googleAuthService;

        setTitle("Finance Advisor - Login");
        setSize(450, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, 450, 550, 20, 20));

        initUI();

        // entry animation
        setOpacity(0f);
        Timer timer = new Timer(10, e -> {
            float opacity = getOpacity();
            opacity += 0.05f;
            if (opacity >= 1f) {
                setOpacity(1f);
                ((Timer) e.getSource()).stop();
            } else {
                setOpacity(opacity);
            }
        });
        timer.start();
    }

    private void initUI() {
        mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(24, 24, 24));
        mainPanel.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60), 1));
        setContentPane(mainPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        // Close Button
        JButton closeBtn = new JButton("X");
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setBorderPainted(false);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> System.exit(0));

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        headerPanel.setOpaque(false);
        headerPanel.add(closeBtn);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(6, 8, 6, 8);
        mainPanel.add(headerPanel, gbc);

        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setOpaque(true);
        cardPanel.setBackground(new Color(33, 33, 33));
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 70), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        GridBagConstraints cardGbc = new GridBagConstraints();
        cardGbc.gridx = 0;
        cardGbc.insets = new Insets(8, 5, 8, 5);
        cardGbc.fill = GridBagConstraints.HORIZONTAL;
        cardGbc.weightx = 1;

        JLabel titleLabel = new JLabel("Welcome Back", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(230, 230, 230));
        cardGbc.gridy = 0;
        cardPanel.add(titleLabel, cardGbc);

        JLabel subLabel = new JLabel("Sign in to continue", SwingConstants.CENTER);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subLabel.setForeground(new Color(165, 165, 165));
        cardGbc.gridy = 1;
        cardGbc.insets = new Insets(0, 5, 20, 5);
        cardPanel.add(subLabel, cardGbc);

        // Email
        emailField = new JTextField();
        emailField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Type your email");
        emailField.putClientProperty(FlatClientProperties.STYLE, "arc:15");
        emailField.setPreferredSize(new Dimension(300, 40));
        emailField.setBackground(new Color(60, 60, 60));
        emailField.setForeground(Color.WHITE);
        emailField.setCaretColor(Color.WHITE);
        cardGbc.gridy = 2;
        cardGbc.insets = new Insets(5, 5, 5, 5);
        cardPanel.add(emailField, cardGbc);

        // Password
        passwordField = new JPasswordField();
        passwordField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Type your password");
        passwordField.putClientProperty(FlatClientProperties.STYLE, "arc:15; showRevealButton:true");
        passwordField.setPreferredSize(new Dimension(300, 40));
        passwordField.setBackground(new Color(60, 60, 60));
        passwordField.setForeground(Color.WHITE);
        passwordField.setCaretColor(Color.WHITE);
        cardGbc.gridy = 3;
        cardPanel.add(passwordField, cardGbc);

        // Login Button
        loginButton = new JButton("LOGIN");
        loginButton.setBackground(new Color(75, 110, 175));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setFocusPainted(false);
        loginButton.putClientProperty(FlatClientProperties.STYLE, "arc:15");
        loginButton.setPreferredSize(new Dimension(300, 45));
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cardGbc.gridy = 4;
        cardGbc.insets = new Insets(20, 5, 10, 5);
        cardPanel.add(loginButton, cardGbc);

        // Google Button
        googleButton = new JButton("Sign in with Google");
        googleButton.setBackground(Color.WHITE);
        googleButton.setForeground(Color.BLACK);
        googleButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        googleButton.setFocusPainted(false);
        googleButton.putClientProperty(FlatClientProperties.STYLE, "arc:15");
        googleButton.setPreferredSize(new Dimension(300, 45));
        googleButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cardGbc.gridy = 5;
        cardGbc.insets = new Insets(5, 5, 10, 5);
        cardPanel.add(googleButton, cardGbc);

        // Register Link
        JButton registerButton = new JButton("Don't have an account? Sign up");
        registerButton.setForeground(new Color(100, 149, 237));
        registerButton.setBorderPainted(false);
        registerButton.setContentAreaFilled(false);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cardGbc.gridy = 6;
        cardPanel.add(registerButton, cardGbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(5, 28, 24, 28);
        mainPanel.add(cardPanel, gbc);

        // Actions
        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> handleRegister());
        googleButton.addActionListener(e -> handleGoogleLogin());
        getRootPane().setDefaultButton(loginButton);
    }

    private void handleLogin() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        try {
            User user = userDAO.login(email, password);
            if (user != null) {
                transitionToDashboard(user);
            } else {
                shakeFrame();
                JOptionPane.showMessageDialog(this, "Invalid Credentials", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleGoogleLogin() {
        setAuthButtonsEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        SwingWorker<Userinfo, Void> worker = new SwingWorker<>() {
            @Override
            protected Userinfo doInBackground() {
                return googleAuthService.authenticate();
            }

            @Override
            protected void done() {
                try {
                    Userinfo info = get();
                    if (info != null) {
                        User user = userDAO.getOrCreateGoogleUser(info.getName(), info.getEmail());
                        if (user != null) {
                            transitionToDashboard(user);
                        } else {
                            JOptionPane.showMessageDialog(LoginFrame.this,
                                    "Unable to create or load Google user account.",
                                    "Sign In Error",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    } else {
                        JOptionPane.showMessageDialog(LoginFrame.this,
                                "Google Sign In Failed.",
                                "Sign In Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(LoginFrame.this,
                            e.getMessage(),
                            "Google Authentication Error",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    setAuthButtonsEnabled(true);
                    setCursor(Cursor.getDefaultCursor());
                }
            }
        };
        worker.execute();
    }

    private void setAuthButtonsEnabled(boolean enabled) {
        loginButton.setEnabled(enabled);
        googleButton.setEnabled(enabled);
    }

    private void transitionToDashboard(User user) {
        // Fade out animation
        Timer timer = new Timer(10, e -> {
            float opacity = getOpacity();
            opacity -= 0.05f;
            if (opacity <= 0f) {
                setOpacity(0f);
                ((Timer) e.getSource()).stop();
                new DashboardFrame(user).setVisible(true);
                this.dispose();
            } else {
                setOpacity(opacity);
            }
        });
        timer.start();
    }

    private void shakeFrame() {
        Point original = getLocation();
        Timer shakeTimer = new Timer(30, new java.awt.event.ActionListener() {
            int i = 0;

            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                int xOffset = (i % 2 == 0) ? 5 : -5;
                setLocation(original.x + xOffset, original.y);
                i++;
                if (i >= 6) {
                    setLocation(original);
                    ((Timer) e.getSource()).stop();
                }
            }
        });
        shakeTimer.start();
    }

    private void handleRegister() {
        // Redesigned simple registration dialog
        JTextField nameField = new JTextField();
        JTextField regEmailField = new JTextField();
        JPasswordField regPasswordField = new JPasswordField();
        JTextField mobileField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Email:"));
        panel.add(regEmailField);
        panel.add(new JLabel("Password:"));
        panel.add(regPasswordField);
        panel.add(new JLabel("Mobile:"));
        panel.add(mobileField);

        int option = JOptionPane.showConfirmDialog(this, panel, "Register New Account", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (option == JOptionPane.OK_OPTION) {
            try {
                User newUser = new User(nameField.getText(), regEmailField.getText(),
                        new String(regPasswordField.getPassword()), mobileField.getText(), null);
                if (userDAO.add(newUser)) {
                    JOptionPane.showMessageDialog(this, "Registration Successful! Please Login.");
                } else {
                    JOptionPane.showMessageDialog(this, "Registration Failed.");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }
}
