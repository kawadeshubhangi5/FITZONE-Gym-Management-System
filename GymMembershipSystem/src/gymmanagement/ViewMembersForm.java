package gymmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import javax.swing.table.TableRowSorter;

public class ViewMembersForm extends JFrame {
	private JTextField searchField;
	private JButton searchButton, resetButton;
	private JTable table;
	private DefaultTableModel model;
public ViewMembersForm() {

    setTitle("FITZONE - View Members");
    setSize(1150, 650);
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setLayout(new BorderLayout(0, 0));

    // Header
    JLabel heading = new JLabel(
        "GYM MEMBERS DIRECTORY", JLabel.CENTER
    );
    heading.setFont(new Font("Arial", Font.BOLD, 25));
    heading.setForeground(new Color(255, 145, 45));
    heading.setOpaque(true);
    heading.setBackground(new Color(18, 25, 45));
    heading.setBorder(
        BorderFactory.createEmptyBorder(20, 10, 20, 10)
    );
    add(heading, BorderLayout.NORTH);

    // Main Panel
    JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
    mainPanel.setBackground(new Color(18, 25, 45));
    mainPanel.setBorder(
        BorderFactory.createEmptyBorder(15, 20, 15, 20)
    );

    // Search Panel
    JPanel searchPanel = new JPanel(
        new FlowLayout(FlowLayout.LEFT, 12, 12)
    );
    searchPanel.setBackground(new Color(25, 35, 55));

    JLabel searchLabel = new JLabel("Search Name / Phone:");
    searchLabel.setForeground(Color.WHITE);
    searchLabel.setFont(new Font("Arial", Font.BOLD, 14));

    searchField = new JTextField(20);
    searchField.setFont(new Font("Arial", Font.PLAIN, 14));
    searchField.setBackground(new Color(38, 50, 72));
    searchField.setForeground(Color.WHITE);
    searchField.setCaretColor(Color.WHITE);

    searchButton = new JButton("Search");
    resetButton = new JButton("Reset");

    styleButton(searchButton, new Color(255, 145, 45));
    styleButton(resetButton, new Color(55, 70, 95));

    searchPanel.add(searchLabel);
    searchPanel.add(searchField);
    searchPanel.add(searchButton);
    searchPanel.add(resetButton);

    mainPanel.add(searchPanel, BorderLayout.NORTH);

    // Table
    String[] columns = {
        "Member ID", "Name", "Age", "Gender",
        "Phone", "Address", "Plan Name",
        "Trainer Name", "Join Date", "Expiry Date"
    };

    model = new DefaultTableModel(columns, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    table = new JTable(model);
    table.setRowHeight(32);
    table.setFont(new Font("Arial", Font.PLAIN, 13));
    table.setBackground(new Color(38, 50, 72));
    table.setForeground(Color.WHITE);
    table.setGridColor(new Color(65, 82, 110));
    table.setSelectionBackground(new Color(255, 145, 45));
    table.setSelectionForeground(Color.WHITE);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

    table.getTableHeader().setFont(
        new Font("Arial", Font.BOLD, 13)
    );
    table.getTableHeader().setBackground(new Color(25, 35, 55));
    table.getTableHeader().setForeground(new Color(255, 145, 45));
    table.getTableHeader().setPreferredSize(new Dimension(0, 38));

    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.getViewport().setBackground(new Color(38, 50, 72));
    scrollPane.setBorder(
        BorderFactory.createLineBorder(new Color(65, 82, 110))
    );

    mainPanel.add(scrollPane, BorderLayout.CENTER);

    // Search Action
    searchButton.addActionListener(e -> {
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this,"Please enter a name or phone number.");
            return;
        }

        TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(model);

        table.setRowSorter(sorter);

        sorter.setRowFilter(RowFilter.regexFilter(
            "(?i)" + java.util.regex.Pattern.quote(keyword), 1, 4
        ));
    });

    // Reset Action
    resetButton.addActionListener(e -> {
        searchField.setText("");
        table.setRowSorter(null);
        loadMembers();
    });

    // Bottom Panel
    JPanel bottomPanel = new JPanel(
        new FlowLayout(FlowLayout.RIGHT, 15, 12)
    );
    bottomPanel.setBackground(new Color(18, 25, 45));

    JButton refreshButton = new JButton("Refresh");
    JButton closeButton = new JButton("Close");

    styleButton(refreshButton, new Color(255, 145, 45));
    styleButton(closeButton, new Color(55, 70, 95));

    refreshButton.addActionListener(e -> {
        table.setRowSorter(null);
        searchField.setText("");
        loadMembers();
    });

    closeButton.addActionListener(e -> dispose());

    bottomPanel.add(refreshButton);
    bottomPanel.add(closeButton);

    add(mainPanel, BorderLayout.CENTER);
    add(bottomPanel, BorderLayout.SOUTH);

    loadMembers();
    setVisible(true);
}

private void styleButton(JButton button, Color color) {
    button.setFont(new Font("Arial", Font.BOLD, 13));
    button.setForeground(Color.WHITE);
    button.setBackground(color);
    button.setFocusPainted(false);
    button.setBorderPainted(false);
    button.setOpaque(true);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setBorder(
        BorderFactory.createEmptyBorder(9, 18, 9, 18)
    );
}
private void loadMembers() {

    model.setRowCount(0);

    String url = "jdbc:mysql://localhost:3306/gym_management";
    String user = "root";
    String password = "root";

    String query = "SELECT m.member_id, m.member_name, m.age, m.gender, "
            + "m.phone, m.address, p.plan_name, t.trainer_name, "
            + "m.join_date, m.expiry_date "
            + "FROM members m "
            + "LEFT JOIN plans p ON m.plan_id = p.plan_id "
            + "LEFT JOIN trainers t ON m.trainer_id = t.trainer_id "
            + "ORDER BY m.member_id";

    try {
        Connection con = DriverManager.getConnection(url, user, password);
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(query);

        while (rs.next()) {
            model.addRow(new Object[] {
                rs.getInt("member_id"),
                rs.getString("member_name"),
                rs.getInt("age"),
                rs.getString("gender"),
                rs.getString("phone"),
                rs.getString("address"),
                rs.getString("plan_name"),
                rs.getString("trainer_name"),
                rs.getDate("join_date"),
                rs.getDate("expiry_date")
            });
        }

        rs.close();
        st.close();
        con.close();

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this,
                "Unable to load members: " + e.getMessage());
    }
}
    public static void main(String[] args) {
        SwingUtilities.invokeLater(ViewMembersForm::new);
    }
}
