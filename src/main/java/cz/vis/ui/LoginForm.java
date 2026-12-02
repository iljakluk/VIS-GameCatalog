package cz.vis.ui;

import cz.vis.service.IAuthService;

import javax.swing.*;
import java.awt.*;

public class LoginForm extends JFrame {

    private final transient IAuthService authService;
    private final transient Runnable onSuccess;
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    public LoginForm(IAuthService authService, Runnable onSuccess) {
        this.authService = authService;
        this.onSuccess = onSuccess;

        setTitle("GameCatalog - Login");
        setSize(360, 190);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(_ -> login());
        panel.add(new JLabel());
        panel.add(loginButton);
        add(panel);
        getRootPane().setDefaultButton(loginButton);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        try {
            if (authService.login(username, password)) {
                onSuccess.run();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.");
            }
        } catch (RuntimeException e) {
            authService.logout();
            JOptionPane.showMessageDialog(this, "Login failed: " + e.getMessage());
        } finally {
            passwordField.setText("");
        }
    }
}
