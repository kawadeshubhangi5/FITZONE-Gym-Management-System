package gymmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MembershipPlansForm extends JFrame {
	
	private DefaultTableModel model;
	private Runnable onPlanChanged;

	private Connection getConnection() throws SQLException {
	    return DriverManager.getConnection(
	        "jdbc:mysql://localhost:3306/gym_management",
	        "root",
	        "root"
	    );
	}
	public MembershipPlansForm() {
	    this(null);
	}


public MembershipPlansForm(Runnable onPlanChanged) {
    this.onPlanChanged = onPlanChanged;

    setTitle("FitZone - Membership Plans");
    setSize(850, 500);
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

    JPanel panel = new JPanel(new BorderLayout(15, 20));
    panel.setBackground(new Color(18, 25, 45));
    panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

    JLabel title = new JLabel("MEMBERSHIP PLANS", JLabel.CENTER);
    title.setFont(new Font("Arial", Font.BOLD, 25));
    title.setForeground(new Color(255, 145, 45));
    panel.add(title, BorderLayout.NORTH);

    String[] columns = {"Plan ID", "Plan Name", "Duration", "Price (₹)"};
    model = new DefaultTableModel(columns, 0);
    JTable table = new JTable(model);

    table.setFont(new Font("Arial", Font.PLAIN, 14));
    table.setRowHeight(30);
    table.setBackground(new Color(38, 50, 72));
    table.setForeground(Color.WHITE);
    table.setGridColor(new Color(70, 80, 100));
    table.setSelectionBackground(new Color(255, 145, 45));
    table.setSelectionForeground(Color.WHITE);

    table.getTableHeader().setBackground(new Color(25, 35, 55));
    table.getTableHeader().setForeground(new Color(255, 145, 45));
    table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

    loadPlans();

    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.getViewport().setBackground(new Color(38, 50, 72));
    panel.add(scrollPane, BorderLayout.CENTER);

    JButton updateButton = new JButton("Update Plan");
    JButton addButton = new JButton("Add New Plan");
    JButton deleteButton = new JButton("Delete Selected Plan");

    styleButton(updateButton);
    styleButton(addButton);
    styleButton(deleteButton);

    updateButton.addActionListener(e -> {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a plan to update.");
            return;
        }

        int planId = (int) model.getValueAt(selectedRow, 0);
        String oldName = model.getValueAt(selectedRow, 1).toString();
        String oldDuration = model.getValueAt(selectedRow, 2).toString()
                .replace(" Month(s)", "");
        String oldFee = model.getValueAt(selectedRow, 3).toString();

        JTextField nameField = new JTextField(oldName);
        JTextField durationField = new JTextField(oldDuration);
        JTextField priceField = new JTextField(oldFee);

        Object[] fields = {
            "Plan Name:", nameField,
            "Duration (Months):", durationField,
            "Price (₹):", priceField
        };

        int result = JOptionPane.showConfirmDialog(
            this, fields, "Update Membership Plan",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                int months = Integer.parseInt(durationField.getText().trim());
                double price = Double.parseDouble(priceField.getText().trim());

                if (name.isEmpty() || months <= 0 || price <= 0) {
                    JOptionPane.showMessageDialog(this, "Enter valid plan details.");
                    return;
                }

                String sql = "UPDATE plans SET plan_name = ?, duration_months = ?, fee = ? WHERE plan_id = ?";

                try (Connection con = getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, name);
                    ps.setInt(2, months);
                    ps.setDouble(3, price);
                    ps.setInt(4, planId);

                    ps.executeUpdate();
                    loadPlans();

                    if (onPlanChanged != null) {
                        onPlanChanged.run();
                    }

                    JOptionPane.showMessageDialog(this, "Membership plan updated successfully!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Duration and price must be valid numbers.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        }
    });

    addButton.addActionListener(e -> {
        JTextField nameField = new JTextField();
        JTextField durationField = new JTextField();
        JTextField priceField = new JTextField();

        Object[] fields = {
            "Plan Name:", nameField,
            "Duration:", durationField,
            "Price (₹):", priceField
        };

        int result = JOptionPane.showConfirmDialog(
            this, fields, "Add Membership Plan",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                int months = Integer.parseInt(durationField.getText().trim());
                double price = Double.parseDouble(priceField.getText().trim());

                if (name.isEmpty() || months <= 0 || price <= 0) {
                    JOptionPane.showMessageDialog(this, "Enter valid plan details.");
                    return;
                }

                String sql = "INSERT INTO plans (plan_name, duration_months, fee) VALUES (?, ?, ?)";

                try (Connection con = getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, name);
                    ps.setInt(2, months);
                    ps.setDouble(3, price);
                    ps.executeUpdate();

                    loadPlans();

                    if (onPlanChanged != null) {
                        onPlanChanged.run();
                    }

                    JOptionPane.showMessageDialog(this, "Membership plan added successfully!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Duration and price must be valid numbers.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        }
    });

    deleteButton.addActionListener(e -> {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a plan to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this plan?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            int planId = (int) model.getValueAt(selectedRow, 0);

            String sql = "DELETE FROM plans WHERE plan_id = ?";

            try (Connection con = getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, planId);
                ps.executeUpdate();

                loadPlans();

                if (onPlanChanged != null) {
                    onPlanChanged.run();
                }

                JOptionPane.showMessageDialog(this, "Membership plan deleted successfully!");

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        }
    });

    JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 5));
    bottom.setBackground(new Color(18, 25, 45));
    bottom.add(addButton);
    bottom.add(deleteButton);
    bottom.add(updateButton);

    panel.add(bottom, BorderLayout.SOUTH);

    add(panel);
    setVisible(true);
}

    private void loadPlans() {
        model.setRowCount(0);

        String sql = "SELECT plan_id, plan_name, duration_months, fee FROM plans";

        try (Connection con = getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("plan_id"),
                    rs.getString("plan_name"),
                    rs.getInt("duration_months") + " Month(s)",
                    rs.getDouble("fee")
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this, "Unable to load plans: " + ex.getMessage()
            );
        }
    }

private void styleButton(JButton button) {
    button.setFont(new Font("Arial", Font.BOLD, 13));
    button.setBackground(new Color(255, 145, 45));
    button.setForeground(Color.WHITE);
    button.setFocusPainted(false);
    button.setBorderPainted(false);
    button.setOpaque(true);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
}

}
