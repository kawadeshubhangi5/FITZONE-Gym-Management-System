
package gymmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AttendanceManagementForm extends JFrame {

    private JTable attendanceTable;
    private DefaultTableModel model;

    private final Color BG = new Color(18, 25, 45);
    private final Color ORANGE = new Color(255, 145, 45);
    private final Color CARD = new Color(38, 50, 72);

    public AttendanceManagementForm() {

        setTitle("FitZone - Attendance Management");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(BG);
        panel.setBorder(
            BorderFactory.createEmptyBorder(15, 20, 20, 20));

        JLabel title = new JLabel(
            "MEMBER ATTENDANCE RECORDS",
            SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setForeground(Color.WHITE);
        title.setOpaque(true);
        title.setBackground(ORANGE);
        title.setBorder(
            BorderFactory.createEmptyBorder(15, 10, 15, 10));

        panel.add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{
                "Attendance ID", "Member ID",
                "Member Name", "Date", "Time"
            }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        attendanceTable = new JTable(model);
        attendanceTable.setFont(
            new Font("Arial", Font.PLAIN, 14));
        attendanceTable.setRowHeight(32);
        attendanceTable.setBackground(CARD);
        attendanceTable.setForeground(Color.WHITE);
        attendanceTable.setGridColor(
            new Color(65, 78, 100));
        attendanceTable.setSelectionBackground(ORANGE);
        attendanceTable.setSelectionForeground(Color.WHITE);

        attendanceTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13));
        attendanceTable.getTableHeader().setBackground(ORANGE);
        attendanceTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane =
            new JScrollPane(attendanceTable);

        scrollPane.getViewport().setBackground(CARD);
        scrollPane.setBorder(
            BorderFactory.createLineBorder(ORANGE));

        panel.add(scrollPane, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        styleButton(refreshButton);

        refreshButton.addActionListener(e -> loadAttendance());

        JPanel bottomPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(BG);
        bottomPanel.add(refreshButton);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        add(panel);

        loadAttendance();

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

    private void loadAttendance() {

        model.setRowCount(0);

        String sql = "SELECT a.attendance_id, a.member_id, "
                + "m.member_name, a.attendance_date, a.attendance_time "
                + "FROM attendance a "
                + "JOIN members m ON a.member_id = m.member_id "
                + "ORDER BY a.attendance_date DESC, "
                + "a.attendance_time DESC";

        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/gym_management",
                "root", "root");
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("attendance_id"),
                    rs.getInt("member_id"),
                    rs.getString("member_name"),
                    rs.getDate("attendance_date"),
                    rs.getTime("attendance_time")
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Database Error: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
            AttendanceManagementForm::new);
    }
}
