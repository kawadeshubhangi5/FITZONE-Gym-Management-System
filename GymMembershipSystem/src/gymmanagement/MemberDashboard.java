package gymmanagement;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class MemberDashboard extends JFrame {

    private int memberId;

    public MemberDashboard(int memberId) {

        this.memberId = memberId;

        setTitle("FitZone - Member Dashboard");
        setSize(650, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("FITZONE MEMBER DASHBOARD",
                SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

        JTextArea detailsArea = new JTextArea();
        detailsArea.setFont(new Font("Arial", Font.PLAIN, 16));
        detailsArea.setEditable(false);
        detailsArea.setMargin(new Insets(15, 15, 15, 15));

        loadMemberDetails(detailsArea);

        panel.add(new JScrollPane(detailsArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();

        JButton attendanceButton = new JButton("Mark Attendance");
        JButton historyButton = new JButton("Attendance History");
        JButton logoutButton = new JButton("Logout");

        buttonPanel.add(attendanceButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(logoutButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        attendanceButton.addActionListener(e -> markAttendance());

        historyButton.addActionListener(e -> showAttendanceHistory());

        logoutButton.addActionListener(e -> dispose());

        add(panel);
        setVisible(true);
    }
    private void markAttendance() {
        String sql = "INSERT INTO attendance (member_id, attendance_date, attendance_time) "
                   + "VALUES (?, CURDATE(), CURTIME())";

        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/gym_management", "root", "root");
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, memberId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Attendance marked successfully!");

        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this,
                    "Attendance already marked for today!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not mark attendance: " + ex.getMessage());
        }
    }
    
    private void showAttendanceHistory() {
        String sql = "SELECT attendance_date, attendance_time "
                   + "FROM attendance WHERE member_id = ? "
                   + "ORDER BY attendance_date DESC";

        StringBuilder history = new StringBuilder();

        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/gym_management", "root", "root");
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, memberId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                history.append("Date: ")
                       .append(rs.getDate("attendance_date"))
                       .append("    Time: ")
                       .append(rs.getTime("attendance_time"))
                       .append("\n");
            }

            if (history.length() == 0) {
                history.append("No attendance records found.");
            }

            JOptionPane.showMessageDialog(this, history.toString(),
                    "Attendance History", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + ex.getMessage());
        }
    }
    private void loadMemberDetails(JTextArea area) {

        String sql = "SELECT m.*, p.plan_name, t.trainer_name "
                + "FROM members m "
                + "LEFT JOIN plans p ON m.plan_id = p.plan_id "
                + "LEFT JOIN trainers t ON m.trainer_id = t.trainer_id "
                + "WHERE m.member_id = ?";

        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/gym_management",
                "root", "root");

             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, memberId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                area.setText(
                        "Welcome, " + rs.getString("member_name") + "!\n\n"
                        + "Member ID: " + rs.getInt("member_id") + "\n"
                        + "Name: " + rs.getString("member_name") + "\n"
                        + "Age: " + rs.getInt("age") + "\n"
                        + "Gender: " + rs.getString("gender") + "\n"
                        + "Phone: " + rs.getString("phone") + "\n"
                        + "Address: " + rs.getString("address") + "\n"
                        + "Membership Plan: " + rs.getString("plan_name") + "\n"
                        + "Trainer: " + rs.getString("trainer_name") + "\n"
                        + "Join Date: " + rs.getDate("join_date") + "\n"
                        + "Expiry Date: " + rs.getDate("expiry_date")
                );

            } else {
                area.setText("Member details not found.");
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + ex.getMessage());
        }
    }
}
