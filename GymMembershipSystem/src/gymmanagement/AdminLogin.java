package gymmanagement;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.DriverManager;
import java.sql.SQLException;

public class AdminLogin extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public AdminLogin() {

        setTitle("FITZONE - Admin Login");
        setSize(420, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(240, 244, 248));

        JPanel loginPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        loginPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );
        loginPanel.setBackground(Color.WHITE);

        JLabel heading = new JLabel(
            "FITZONE ADMIN LOGIN", JLabel.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 21));
        heading.setForeground(new Color(30, 45, 65));

        JLabel usernameLabel = new JLabel("Username:");
        usernameField = new JTextField(18);

        JLabel passwordLabel = new JLabel("Password:");
        passwordField = new JPasswordField(18);

        JButton loginButton = new JButton("Login");
        loginButton.setBackground(new Color(30, 45, 65));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);

        loginPanel.add(heading);
        loginPanel.add(usernameLabel);
        loginPanel.add(usernameField);
        loginPanel.add(passwordLabel);
        loginPanel.add(passwordField);
        loginPanel.add(loginButton);

        mainPanel.add(loginPanel);
        add(mainPanel);

        loginButton.addActionListener(e -> login());

        getRootPane().setDefaultButton(loginButton);

        setVisible(true);
    }
    
private void login() {
    String username = usernameField.getText().trim();
    String password = new String(passwordField.getPassword());

    String url = "jdbc:mysql://localhost:3306/gym_management";
    String user = "root";
    String dbPassword = "root";

    String sql = "SELECT admin_id FROM admins WHERE username = ? AND password = ?";

    try (Connection con = DriverManager.getConnection(url, user, dbPassword);
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, username);
        ps.setString(2, password);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Login successful!");
                dispose();
                new GymDashboard();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
                );
                passwordField.setText("");
            }
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Database connection failed:\n" + ex.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
         public static void main(String[] args) {
             SwingUtilities.invokeLater(() -> new WelcomePage());
          }
}
