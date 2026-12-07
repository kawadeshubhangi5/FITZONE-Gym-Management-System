package gymmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TrainersManagementForm extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private Runnable onTrainerChanged;
    

    public TrainersManagementForm() {
        this(null);
    }

    public TrainersManagementForm(Runnable onTrainerChanged) {
        this.onTrainerChanged = onTrainerChanged;

        setTitle("FitZone - Trainers Management");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Color bg = new Color(18, 25, 45);
        Color orange = new Color(255, 145, 45);
        Color card = new Color(38, 50, 72);

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(bg);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));

        JLabel heading = new JLabel(
            "TRAINERS MANAGEMENT", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 23));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(orange);
        heading.setBorder(
            BorderFactory.createEmptyBorder(15, 10, 15, 10));

        panel.add(heading, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{"Trainer ID", "Trainer Name",
                "Phone", "Specialization", "Salary"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setBackground(card);
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(65, 78, 100));
        table.setSelectionBackground(orange);
        table.setSelectionForeground(Color.WHITE);

        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(orange);
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(card);
        scrollPane.setBorder(BorderFactory.createLineBorder(orange));

        panel.add(scrollPane, BorderLayout.CENTER);

        JButton addButton = new JButton("Add Trainer");
        JButton updateButton = new JButton("Update Selected Trainer");
        JButton deleteButton = new JButton("Delete Selected Trainer");
        JButton refreshButton = new JButton("Refresh");

        styleButton(addButton);
        styleButton(updateButton);
        styleButton(deleteButton);
        styleButton(refreshButton);

        addButton.addActionListener(e -> addTrainer());
        updateButton.addActionListener(e -> updateTrainer());
        deleteButton.addActionListener(e -> deleteTrainer());
        refreshButton.addActionListener(e -> loadTrainers());

        JPanel bottom = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 5));
        bottom.setBackground(bg);

        bottom.add(refreshButton);
        bottom.add(addButton);
        bottom.add(updateButton);
        bottom.add(deleteButton);

        panel.add(bottom, BorderLayout.SOUTH);

        add(panel);

        loadTrainers();

        if (onTrainerChanged != null) {
            onTrainerChanged.run();
        }
    }
    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(new Color(255, 145, 45));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(
            BorderFactory.createEmptyBorder(10, 14, 10, 14));
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/gym_management",
            "root",
            "root"
        );
    }
    private void loadTrainers() {
        model.setRowCount(0);

        String sql = "SELECT trainer_id, trainer_name, phone, "
                   + "specialization, salary FROM trainers "
                   + "ORDER BY trainer_id";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("trainer_id"),
                    rs.getString("trainer_name"),
                    rs.getString("phone"),
                    rs.getString("specialization"),
                    rs.getBigDecimal("salary")
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this, "Unable to load trainers: " + ex.getMessage());
        }
    }
    private void addTrainer() {
        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField specializationField = new JTextField();
        JTextField salaryField = new JTextField();

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));

        form.add(new JLabel("Trainer Name:"));
        form.add(nameField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Specialization:"));
        form.add(specializationField);
        form.add(new JLabel("Salary:"));
        form.add(salaryField);

        int result = JOptionPane.showConfirmDialog(
            this, form, "Add New Trainer",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return;

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String specialization = specializationField.getText().trim();
        String salaryText = salaryField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Trainer name is required.");
            return;
        }

        if (phone.length() > 15) {
            JOptionPane.showMessageDialog(this,
                "Phone number cannot exceed 15 characters.");
            return;
        }

        java.math.BigDecimal salary = null;

        if (!salaryText.isEmpty()) {
            try {
                salary = new java.math.BigDecimal(salaryText);

                if (salary.compareTo(java.math.BigDecimal.ZERO) < 0) {
                    JOptionPane.showMessageDialog(this,
                        "Salary cannot be negative.");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                    "Enter a valid salary.");
                return;
            }
        }

        String sql = "INSERT INTO trainers "
                   + "(trainer_name, phone, specialization, salary) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, phone.isEmpty() ? null : phone);
            ps.setString(3, specialization.isEmpty()
                ? null : specialization);

            if (salary == null) {
                ps.setNull(4, Types.DECIMAL);
            } else {
                ps.setBigDecimal(4, salary);
            }

            ps.executeUpdate();
            loadTrainers();

            if (onTrainerChanged != null) {
                onTrainerChanged.run();
            }

            JOptionPane.showMessageDialog(this,
                "Trainer added successfully!");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Unable to add trainer: " + ex.getMessage());
        }
    }
    private void updateTrainer() {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a trainer to update.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        int trainerId = (int) model.getValueAt(modelRow, 0);

        String oldName = model.getValueAt(modelRow, 1).toString();
        String oldPhone = model.getValueAt(modelRow, 2) == null
                ? "" : model.getValueAt(modelRow, 2).toString();
        String oldSpecialization = model.getValueAt(modelRow, 3) == null
                ? "" : model.getValueAt(modelRow, 3).toString();
        String oldSalary = model.getValueAt(modelRow, 4) == null
                ? "" : model.getValueAt(modelRow, 4).toString();

        JTextField nameField = new JTextField(oldName);
        JTextField phoneField = new JTextField(oldPhone);
        JTextField specializationField = new JTextField(oldSpecialization);
        JTextField salaryField = new JTextField(oldSalary);

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));

        form.add(new JLabel("Trainer Name:"));
        form.add(nameField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Specialization:"));
        form.add(specializationField);
        form.add(new JLabel("Salary:"));
        form.add(salaryField);

        int result = JOptionPane.showConfirmDialog(
            this, form, "Update Trainer",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return;

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String specialization = specializationField.getText().trim();
        String salaryText = salaryField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()
                || specialization.isEmpty() || salaryText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please fill in all trainer details.");
            return;
        }

        if (phone.length() > 15) {
            JOptionPane.showMessageDialog(this,
                "Phone number cannot exceed 15 characters.");
            return;
        }

        try {
            java.math.BigDecimal salary =
                new java.math.BigDecimal(salaryText);

            if (salary.signum() <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Salary must be greater than zero.");
                return;
            }

            String sql = "UPDATE trainers SET trainer_name = ?, "
                    + "phone = ?, specialization = ?, salary = ? "
                    + "WHERE trainer_id = ?";

            try (Connection con = getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, phone);
                ps.setString(3, specialization);
                ps.setBigDecimal(4, salary);
                ps.setInt(5, trainerId);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    loadTrainers();

                    if (onTrainerChanged != null) {
                        onTrainerChanged.run();
                    }

                    JOptionPane.showMessageDialog(this,
                        "Trainer updated successfully!");
                }
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid salary.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Unable to update trainer: " + ex.getMessage());
        }
    }
    private void deleteTrainer() {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a trainer to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this trainer?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        int trainerId = (int) model.getValueAt(
            table.convertRowIndexToModel(selectedRow), 0);

        String sql = "DELETE FROM trainers WHERE trainer_id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, trainerId);
            int rows = ps.executeUpdate();

            loadTrainers();

            if (rows > 0) {
                if (onTrainerChanged != null) {
                    onTrainerChanged.run();
                }

                JOptionPane.showMessageDialog(this,
                    "Trainer deleted successfully!");
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Unable to delete trainer: " + ex.getMessage());
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TrainersManagementForm form =
                new TrainersManagementForm();
            form.setVisible(true);
        });
    }
}
