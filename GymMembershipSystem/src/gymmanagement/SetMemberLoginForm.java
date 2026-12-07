package gymmanagement;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;

public class SetMemberLoginForm extends JFrame {

    private JTextField idField, usernameField;
    private JPasswordField passwordField;

    public SetMemberLoginForm() {

        setTitle("FitZone - Set Member Login");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        idField = new JTextField();
        usernameField = new JTextField();
        passwordField = new JPasswordField();

        JButton saveButton = new JButton("Set Login Details");

        panel.add(new JLabel("Member ID:"));
        panel.add(idField);

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        panel.add(new JLabel(""));
        panel.add(saveButton);

        saveButton.addActionListener(e -> saveLoginDetails());

        add(panel);
        setVisible(true);
    }

    private String hashPassword(String password) throws Exception {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
            password.toCharArray(), salt, 65536, 256
        );

        SecretKeyFactory factory =
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        return Base64.getEncoder().encodeToString(salt)
                + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    private void saveLoginDetails() {

        String memberId = idField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (memberId.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        try {
            String hashedPassword = hashPassword(password);

            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/gym_management",
                "root",
                "root"
            );

            String sql = "UPDATE members SET username=?, password=? "
                       + "WHERE member_id=? AND (username IS NULL OR password IS NULL)";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, username);
            pst.setString(2, hashedPassword);
            pst.setInt(3, Integer.parseInt(memberId));

            int rows = pst.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this,
                    "Login details set successfully!");
                idField.setText("");
                usernameField.setText("");
                passwordField.setText("");
            } else {
                JOptionPane.showMessageDialog(this,
                    "Member not found or login details already exist.");
            }

            con.close();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid Member ID.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SetMemberLoginForm());
    }
}