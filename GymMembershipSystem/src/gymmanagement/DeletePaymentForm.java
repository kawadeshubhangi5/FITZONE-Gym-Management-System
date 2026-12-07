package gymmanagement;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class DeletePaymentForm extends JFrame {

    private JTextField paymentIdField;
    private JTextArea detailsArea;

    private final Color BG = new Color(18, 25, 45);
    private final Color ORANGE = new Color(255, 145, 45);
    private final Color CARD = new Color(38, 50, 72);
    private final Color WHITE = Color.WHITE;

    public DeletePaymentForm() {

        setTitle("FitZone - Delete Payment");
        setSize(550, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel heading = new JLabel("DELETE PAYMENT", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 23));
        heading.setForeground(ORANGE);
        heading.setOpaque(true);
        heading.setBackground(CARD);
        heading.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        mainPanel.add(heading, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(BG);

        JPanel searchPanel = new JPanel(new GridLayout(2, 1, 5, 8));
        searchPanel.setBackground(BG);

        JLabel idLabel = new JLabel("Enter Payment ID from Payment History:");
        idLabel.setForeground(WHITE);
        idLabel.setFont(new Font("Arial", Font.BOLD, 14));

        paymentIdField = new JTextField();
        paymentIdField.setFont(new Font("Arial", Font.PLAIN, 15));
        paymentIdField.setBackground(CARD);
        paymentIdField.setForeground(WHITE);
        paymentIdField.setCaretColor(ORANGE);
        paymentIdField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ORANGE),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        searchPanel.add(idLabel);
        searchPanel.add(paymentIdField);

        centerPanel.add(searchPanel, BorderLayout.NORTH);

        detailsArea = new JTextArea(7, 30);
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        detailsArea.setBackground(CARD);
        detailsArea.setForeground(WHITE);
        detailsArea.setCaretColor(WHITE);
        detailsArea.setText("Enter a Payment ID and click Find Payment.");
        detailsArea.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JScrollPane scrollPane = new JScrollPane(detailsArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(ORANGE));

        centerPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        JButton findButton = new JButton("Find Payment");
        JButton deleteButton = new JButton("Delete Payment");
        JButton closeButton = new JButton("Close");

        styleButton(findButton);
        styleButton(deleteButton);
        styleButton(closeButton);

        deleteButton.setBackground(new Color(190, 55, 55));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        buttons.setBackground(BG);
        buttons.add(findButton);
        buttons.add(deleteButton);
        buttons.add(closeButton);

        mainPanel.add(buttons, BorderLayout.SOUTH);
        add(mainPanel);

        findButton.addActionListener(e -> findPayment());
        deleteButton.addActionListener(e -> deletePayment());
        closeButton.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(ORANGE);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/gym_management",
            "root",
            "root"
        );
    }

    private int getPaymentId() {
        return Integer.parseInt(paymentIdField.getText().trim());
    }

    private void findPayment() {
        try {
            int id = getPaymentId();

            String sql = "SELECT payment_id, member_id, amount, "
                       + "payment_date, valid_until, payment_method "
                       + "FROM payments WHERE payment_id = ?";

            try (Connection con = getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        detailsArea.setText(
                            "Payment ID: " + rs.getInt("payment_id") +
                            "\nMember ID: " + rs.getInt("member_id") +
                            "\nAmount: ₹" + rs.getBigDecimal("amount") +
                            "\nPayment Date: " + rs.getDate("payment_date") +
                            "\nValid Until: " + rs.getDate("valid_until") +
                            "\nMethod: " + rs.getString("payment_method")
                        );
                    } else {
                        detailsArea.setText("Payment ID not found.");
                    }
                }
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid numeric Payment ID.");
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void deletePayment() {
        try {
            int id = getPaymentId();

            String selectSql =
                "SELECT member_id, amount, payment_date "
              + "FROM payments WHERE payment_id = ?";

            try (Connection con = getConnection();
                 PreparedStatement select = con.prepareStatement(selectSql)) {

                select.setInt(1, id);

                try (ResultSet rs = select.executeQuery()) {
                    if (!rs.next()) {
                        JOptionPane.showMessageDialog(this,
                            "Payment ID not found. Nothing was deleted.");
                        return;
                    }

                    String summary =
                        "Payment ID: " + id +
                        "\nMember ID: " + rs.getInt("member_id") +
                        "\nAmount: ₹" + rs.getBigDecimal("amount") +
                        "\nPayment Date: " + rs.getDate("payment_date");

                    int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to permanently delete this payment?\n\n"
                            + summary,
                        "Confirm Payment Deletion",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                    );

                    if (confirm != JOptionPane.YES_OPTION) {
                        return;
                    }
                }

                String deleteSql = "DELETE FROM payments WHERE payment_id = ?";

                try (PreparedStatement delete =
                         con.prepareStatement(deleteSql)) {

                    delete.setInt(1, id);
                    int rows = delete.executeUpdate();

                    if (rows > 0) {
                        JOptionPane.showMessageDialog(this,
                            "Payment deleted successfully.");
                        paymentIdField.setText("");
                        detailsArea.setText(
                            "Payment deleted. Find another Payment ID.");
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "Payment was not found; nothing was deleted.");
                    }
                }
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid numeric Payment ID.");
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void showDatabaseError(SQLException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Database error:\n" + ex.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DeletePaymentForm::new);
    }
}
