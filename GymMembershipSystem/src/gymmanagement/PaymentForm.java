package gymmanagement;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class PaymentForm extends JFrame {

    private JTextField memberIdField, amountField;
    private JTextField paymentDateField, validUntilField;
    private JComboBox<String> methodBox;
    private Runnable onPaymentSaved;

    public PaymentForm() {
        this(null);
    }


public PaymentForm(Runnable onPaymentSaved) {
    this.onPaymentSaved = onPaymentSaved;

    setTitle("FitZone - Payment Management");
    setSize(600, 500);
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

    JPanel mainPanel = new JPanel(new BorderLayout(15, 20));
    mainPanel.setBackground(new Color(18, 25, 45));
    mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

    JLabel heading = new JLabel("RECORD PAYMENT", JLabel.CENTER);
    heading.setFont(new Font("Arial", Font.BOLD, 24));
    heading.setForeground(new Color(255, 145, 45));

    mainPanel.add(heading, BorderLayout.NORTH);

    JPanel formPanel = new JPanel(new GridLayout(5, 2, 15, 18));
    formPanel.setBackground(new Color(18, 25, 45));

    memberIdField = new JTextField();
    amountField = new JTextField();
    paymentDateField = new JTextField("2026-10-28");
    validUntilField = new JTextField();

    methodBox = new JComboBox<>(new String[]{
        "Cash", "Card", "UPI", "Online"
    });

    JLabel[] labels = {
        new JLabel("Member ID:"),
        new JLabel("Amount (₹):"),
        new JLabel("Payment Date (YYYY-MM-DD):"),
        new JLabel("Valid Until (YYYY-MM-DD):"),
        new JLabel("Payment Method:")
    };

    JTextField[] fields = {
        memberIdField, amountField, paymentDateField, validUntilField
    };

    for (JLabel label : labels) {
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(Color.WHITE);
    }

    for (JTextField field : fields) {
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBackground(new Color(38, 50, 72));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 145, 45)),
            BorderFactory.createEmptyBorder(7, 9, 7, 9)
        ));
    }

    methodBox.setFont(new Font("Arial", Font.PLAIN, 14));
    methodBox.setBackground(new Color(38, 50, 72));
    methodBox.setForeground(Color.WHITE);

    formPanel.add(labels[0]);
    formPanel.add(memberIdField);
    formPanel.add(labels[1]);
    formPanel.add(amountField);
    formPanel.add(labels[2]);
    formPanel.add(paymentDateField);
    formPanel.add(labels[3]);
    formPanel.add(validUntilField);
    formPanel.add(labels[4]);
    formPanel.add(methodBox);

    mainPanel.add(formPanel, BorderLayout.CENTER);

    JButton saveButton = new JButton("SAVE PAYMENT");
    JButton clearButton = new JButton("CLEAR");

    styleButton(saveButton);
    styleButton(clearButton);

    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
    buttonPanel.setBackground(new Color(18, 25, 45));
    buttonPanel.add(saveButton);
    buttonPanel.add(clearButton);

    mainPanel.add(buttonPanel, BorderLayout.SOUTH);

    add(mainPanel);

    saveButton.addActionListener(e -> savePayment());
    clearButton.addActionListener(e -> clearFields());

    setVisible(true);
}

private void styleButton(JButton button) {
    button.setFont(new Font("Arial", Font.BOLD, 13));
    button.setBackground(new Color(255, 145, 45));
    button.setForeground(Color.WHITE);
    button.setFocusPainted(false);
    button.setBorderPainted(false);
    button.setOpaque(true);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
}
private Connection getConnection() throws SQLException {
    return DriverManager.getConnection(
        "jdbc:mysql://localhost:3306/gym_management",
        "root",
        "root"
    );
}
private void savePayment() {
    try {
        int memberId = Integer.parseInt(memberIdField.getText().trim());
        double amount = Double.parseDouble(amountField.getText().trim());

        Date paymentDate = Date.valueOf(paymentDateField.getText().trim());
        Date validUntil = Date.valueOf(validUntilField.getText().trim());

        if (memberId <= 0 || amount <= 0) {
            JOptionPane.showMessageDialog(this,
                "Member ID and amount must be greater than zero.");
            return;
        }

        String method = (String) methodBox.getSelectedItem();

        String sql = "INSERT INTO payments "
                + "(member_id, amount, payment_date, valid_until, payment_method) "
                + "SELECT ?, ?, ?, ?, ? "
                + "WHERE EXISTS (SELECT 1 FROM members WHERE member_id = ?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, memberId);
            ps.setDouble(2, amount);
            ps.setDate(3, paymentDate);
            ps.setDate(4, validUntil);
            ps.setString(5, method);
            ps.setInt(6, memberId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this,
                    "Payment recorded successfully!");
                clearFields();

                if (onPaymentSaved != null) {
                    onPaymentSaved.run();
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "Member ID not found. Please enter a valid Member ID.");
            }
        }

    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this,
            "Enter a valid numeric Member ID and amount.");
    } catch (IllegalArgumentException ex) {
        JOptionPane.showMessageDialog(this,
            "Enter dates in YYYY-MM-DD format.");
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this,
            "Payment could not be saved.\n" + ex.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE);
    }
}
    private void clearFields() {
        memberIdField.setText("");
        amountField.setText("");
        paymentDateField.setText("");
        validUntilField.setText("");
        methodBox.setSelectedIndex(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PaymentForm::new);
    }
}
