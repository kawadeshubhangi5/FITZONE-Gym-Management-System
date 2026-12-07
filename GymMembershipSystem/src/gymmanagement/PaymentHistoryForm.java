package gymmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PaymentHistoryForm extends JFrame {

    private DefaultTableModel model;
    private JTable table;

    private final Color BG = new Color(18, 25, 45);
    private final Color ORANGE = new Color(255, 145, 45);
    private final Color CARD = new Color(38, 50, 72);

    public PaymentHistoryForm() {

        setTitle("FitZone - Payment History");
        setSize(950, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBackground(BG);
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 20, 20, 20));

        JLabel heading = new JLabel("PAYMENT HISTORY", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(ORANGE);
        heading.setBorder(
            BorderFactory.createEmptyBorder(18, 10, 18, 10));

        mainPanel.add(heading, BorderLayout.NORTH);

        String[] columns = {
            "Payment ID", "Member ID", "Amount (₹)",
            "Payment Date", "Valid Until", "Payment Method"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setBackground(CARD);
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(65, 78, 100));
        table.setSelectionBackground(ORANGE);
        table.setSelectionForeground(Color.WHITE);

        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(ORANGE);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(CARD);
        scrollPane.setBorder(
            BorderFactory.createLineBorder(ORANGE));

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        styleButton(refreshButton);
        styleButton(closeButton);

        JPanel bottomPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 12, 5));
        bottomPanel.setBackground(BG);
        bottomPanel.add(refreshButton);
        bottomPanel.add(closeButton);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        refreshButton.addActionListener(e -> loadPayments());
        closeButton.addActionListener(e -> dispose());

        loadPayments();
        setVisible(true);
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(ORANGE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(
            BorderFactory.createEmptyBorder(10, 18, 10, 18));
    }

    private void loadPayments() {

        model.setRowCount(0);

        String url = "jdbc:mysql://localhost:3306/gym_management";
        String user = "root";
        String password = "root";

        String sql = "SELECT payment_id, member_id, amount, "
                   + "payment_date, valid_until, payment_method "
                   + "FROM payments ORDER BY payment_date DESC, payment_id DESC";

        try (Connection con = DriverManager.getConnection(
                    url, user, password);
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("payment_id"),
                    rs.getInt("member_id"),
                    rs.getBigDecimal("amount"),
                    rs.getDate("payment_date"),
                    rs.getDate("valid_until"),
                    rs.getString("payment_method")
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load payment history.\n" + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PaymentHistoryForm::new);
    }
}
