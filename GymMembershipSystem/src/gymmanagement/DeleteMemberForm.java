package gymmanagement;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class DeleteMemberForm extends JFrame {

    private JTextField idField;
    private Runnable onMemberDeleted;

    public DeleteMemberForm() {
        this(null);
    }


public DeleteMemberForm(Runnable onMemberDeleted) {
    this.onMemberDeleted = onMemberDeleted;

    setTitle("FitZone - Delete Member");
    setSize(500, 350);
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

    JPanel mainPanel = new JPanel(new BorderLayout(15, 20));
    mainPanel.setBackground(new Color(18, 25, 45));
    mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 35, 30, 35));

    JLabel heading = new JLabel("DELETE GYM MEMBER", JLabel.CENTER);
    heading.setFont(new Font("Arial", Font.BOLD, 23));
    heading.setForeground(new Color(255, 145, 45));

    JPanel formPanel = new JPanel(new GridLayout(2, 1, 10, 12));
    formPanel.setBackground(new Color(18, 25, 45));

    JLabel idLabel = new JLabel("Enter Member ID:");
    idLabel.setFont(new Font("Arial", Font.BOLD, 15));
    idLabel.setForeground(Color.WHITE);

    idField = new JTextField();
    idField.setFont(new Font("Arial", Font.PLAIN, 16));
    idField.setBackground(new Color(38, 50, 72));
    idField.setForeground(Color.WHITE);
    idField.setCaretColor(Color.WHITE);
    idField.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(255, 145, 45)),
        BorderFactory.createEmptyBorder(8, 10, 8, 10)
    ));

    formPanel.add(idLabel);
    formPanel.add(idField);

    JButton deleteButton = new JButton("DELETE MEMBER");
    deleteButton.setFont(new Font("Arial", Font.BOLD, 14));
    deleteButton.setBackground(new Color(255, 145, 45));
    deleteButton.setForeground(Color.WHITE);
    deleteButton.setFocusPainted(false);
    deleteButton.setBorderPainted(false);
    deleteButton.setOpaque(true);
    deleteButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

    deleteButton.addActionListener(e -> deleteMember());

    mainPanel.add(heading, BorderLayout.NORTH);
    mainPanel.add(formPanel, BorderLayout.CENTER);
    mainPanel.add(deleteButton, BorderLayout.SOUTH);

    add(mainPanel);
    setVisible(true);

    }

private void deleteMember() {

    String idText = idField.getText().trim();

    if (idText.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter Member ID.");
        return;
    }

    int memberId;

    try {
        memberId = Integer.parseInt(idText);
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Member ID must be a number.");
        return;
    }

    int confirm = JOptionPane.showConfirmDialog(
        this,
        "Are you sure you want to delete Member ID " + memberId + "?",
        "Confirm Deletion",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE
    );

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    String url = "jdbc:mysql://localhost:3306/gym_management";
    String user = "root";
    String password = "root";

    String checkSql = "SELECT COUNT(*) FROM payments WHERE member_id = ?";

    try (Connection checkCon = DriverManager.getConnection(url, user, password);
         PreparedStatement checkPs = checkCon.prepareStatement(checkSql)) {

        checkPs.setInt(1, memberId);

        try (ResultSet rs = checkPs.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(this,
                    "Cannot delete this member because payment records exist.");
                return;
            }
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage());
        return;
    }

    String sql = "DELETE FROM members WHERE member_id = ?";

    try (Connection con = DriverManager.getConnection(url, user, password);
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, memberId);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            if (onMemberDeleted != null) {
                onMemberDeleted.run();
            }

            JOptionPane.showMessageDialog(this,
                "Member deleted successfully!");
            idField.setText("");

        } else {
            JOptionPane.showMessageDialog(this, "Member ID not found.");
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this,
            "Could not delete member.\n" + ex.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}


    public static void main(String[] args) {
        SwingUtilities.invokeLater(DeleteMemberForm::new);
    }
}
