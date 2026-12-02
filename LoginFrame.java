import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {

        setTitle("Cafe Management System - Login");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(45, 35, 30));

        JLabel title = new JLabel("CAFE MANAGEMENT");
        title.setBounds(90, 30, 300, 35);
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setForeground(Color.WHITE);
        panel.add(title);

        JLabel userLabel = new JLabel("Username");
        userLabel.setBounds(65, 105, 100, 25);
        userLabel.setForeground(Color.WHITE);
        panel.add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(165, 105, 200, 30);
        panel.add(usernameField);

        JLabel passLabel = new JLabel("Password");
        passLabel.setBounds(65, 155, 100, 25);
        passLabel.setForeground(Color.WHITE);
        panel.add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(165, 155, 200, 30);
        panel.add(passwordField);

        JButton loginButton = new JButton("LOGIN");
        loginButton.setBounds(145, 220, 150, 40);
        loginButton.setBackground(new Color(190, 130, 75));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        panel.add(loginButton);

        loginButton.addActionListener(e -> login());

        add(panel);
        setVisible(true);
    }

    private void login() {

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Please enter username and password."
            );
            return;
        }

        String sql = "SELECT * FROM staff WHERE username = ? AND password = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    JOptionPane.showMessageDialog(
                        this, "Login Successful! Welcome " +
                        rs.getString("staff_name")
                    );

                    dispose();
                    new Dashboard();
                } else {
                    JOptionPane.showMessageDialog(
                        this, "Invalid username or password."
                    );
                }
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this, "Database Error: " + ex.getMessage()
            );
        }
    }
}
