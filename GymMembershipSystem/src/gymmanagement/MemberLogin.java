package gymmanagement;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;

public class MemberLogin extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public MemberLogin() {

        setTitle("FitZone - Member Login");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("FITZONE MEMBER LOGIN");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBounds(75, 30, 300, 35);
        panel.add(title);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(60, 100, 100, 30);
        panel.add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(160, 100, 210, 30);
        panel.add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(60, 150, 100, 30);
        panel.add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(160, 150, 210, 30);
        panel.add(passwordField);

        JButton loginButton = new JButton("Login");
        loginButton.setBounds(160, 210, 100, 35);
        panel.add(loginButton);

        loginButton.addActionListener(e -> loginMember());

        add(panel);
        setVisible(true);
    }

    private void loginMember() {

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter username and password.");
            return;
        }

        try {
            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/gym_management",
                    "root",
                    "root"
            );

            String sql = "SELECT member_id, password FROM members WHERE username=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String storedPassword = rs.getString("password");

                if (storedPassword != null &&
                        verifyPassword(password, storedPassword)) {

                    int memberId = rs.getInt("member_id");

                    JOptionPane.showMessageDialog(this,
                            "Member Login Successful!");

                    new MemberDashboard(memberId);
                    dispose();

                    // Member Dashboard next step

                } else {
                    JOptionPane.showMessageDialog(this,
                            "Invalid username or password.");
                }

            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid username or password.");
            }

            con.close();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + ex.getMessage());
        }
    }
    private boolean verifyPassword(String enteredPassword, String storedPassword) {
        try {
            String[] parts = storedPassword.split(":");

            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[1]);

            KeySpec spec = new PBEKeySpec(
                    enteredPassword.toCharArray(), salt, 65536, 256);

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] actualHash = factory.generateSecret(spec).getEncoded();

            return MessageDigest.isEqual(expectedHash, actualHash);

        } catch (Exception ex) {
            return false;
        }
    }
    
    public static void main(String[] args) {
        new MemberLogin();
    }
}
