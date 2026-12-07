package gymmanagement;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class UpdateMemberForm extends JFrame {

	private JTextField idField, nameField, ageField;
	private JTextField searchField;
	private Runnable onMemberUpdated;
    private JTextField phoneField, addressField;
    private JTextField joinDateField, expiryDateField;
    private JComboBox<String> genderBox;
    private JButton updateButton;


public UpdateMemberForm() {
    this(null);
}

public UpdateMemberForm(Runnable onMemberUpdated) {
    this.onMemberUpdated = onMemberUpdated;

    setTitle("FITZONE - Update Member");
    setSize(700, 720);
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

    JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
    mainPanel.setBackground(new Color(18, 25, 45));
    mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

    JLabel heading = new JLabel("UPDATE MEMBER DETAILS", JLabel.CENTER);
    heading.setFont(new Font("Arial", Font.BOLD, 24));
    heading.setForeground(new Color(255, 145, 45));
    heading.setBorder(BorderFactory.createEmptyBorder(10, 10, 15, 10));

    JPanel topPanel = new JPanel(new BorderLayout(5, 10));
    topPanel.setBackground(new Color(18, 25, 45));
    topPanel.add(heading, BorderLayout.NORTH);

    JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
    searchPanel.setBackground(new Color(25, 35, 55));

    searchField = new JTextField(15);
    searchField.setFont(new Font("Arial", Font.PLAIN, 14));

    JButton findButton = new JButton("Find");
    JButton clearSearchButton = new JButton("Clear Search");

    styleButton(findButton, new Color(255, 145, 45));
    styleButton(clearSearchButton, new Color(75, 90, 115));

    JLabel searchLabel = new JLabel("Search ID / Name / Phone:");
    searchLabel.setForeground(Color.WHITE);

    searchPanel.add(searchLabel);
    searchPanel.add(searchField);
    searchPanel.add(findButton);
    searchPanel.add(clearSearchButton);

    topPanel.add(searchPanel, BorderLayout.SOUTH);
    mainPanel.add(topPanel, BorderLayout.NORTH);

    JPanel formPanel = new JPanel(new GridLayout(8, 2, 15, 15));
    formPanel.setBackground(new Color(25, 35, 55));
    formPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

    idField = new JTextField();
    nameField = new JTextField();
    ageField = new JTextField();

    genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});

    phoneField = new JTextField();
    addressField = new JTextField();
    joinDateField = new JTextField();
    expiryDateField = new JTextField();

    addFormRow(formPanel, "Member ID:", idField);
    addFormRow(formPanel, "Member Name:", nameField);
    addFormRow(formPanel, "Age:", ageField);
    addFormRow(formPanel, "Gender:", genderBox);
    addFormRow(formPanel, "Phone:", phoneField);
    addFormRow(formPanel, "Address:", addressField);
    addFormRow(formPanel, "Join Date (YYYY-MM-DD):", joinDateField);
    addFormRow(formPanel, "Expiry Date (YYYY-MM-DD):", expiryDateField);

    mainPanel.add(formPanel, BorderLayout.CENTER);

    updateButton = new JButton("Update Member");
    updateButton.setEnabled(false);

    JButton clearButton = new JButton("Clear Fields");

    styleButton(updateButton, new Color(255, 145, 45));
    styleButton(clearButton, new Color(75, 90, 115));

    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
    buttonPanel.setBackground(new Color(18, 25, 45));
    buttonPanel.add(updateButton);
    buttonPanel.add(clearButton);

    mainPanel.add(buttonPanel, BorderLayout.SOUTH);

    add(mainPanel);

    updateButton.addActionListener(e -> updateMember());
    clearButton.addActionListener(e -> clearFields());

    findButton.addActionListener(e -> searchMemberByKeyword());

    clearSearchButton.addActionListener(e -> {
        searchField.setText("");
        clearFields();
        updateButton.setEnabled(false);
    });

    setVisible(true);
}
private void searchMemberByKeyword() {
    String keyword = searchField.getText().trim();

    if (keyword.isEmpty()) {
        updateButton.setEnabled(false);
        JOptionPane.showMessageDialog(this,
                "Enter Member ID, Name or Phone Number.");
        return;
    }

    String sql = "SELECT * FROM members WHERE CAST(member_id AS CHAR)=? "
            + "OR LOWER(TRIM(member_name))=LOWER(TRIM(?)) OR phone=?";

    try (Connection con = getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, keyword);
        ps.setString(2, keyword);
        ps.setString(3, keyword);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                idField.setText(rs.getString("member_id"));
                nameField.setText(rs.getString("member_name"));
                ageField.setText(rs.getString("age"));
                genderBox.setSelectedItem(rs.getString("gender"));
                phoneField.setText(rs.getString("phone"));
                addressField.setText(rs.getString("address"));
                joinDateField.setText(rs.getString("join_date"));
                expiryDateField.setText(rs.getString("expiry_date"));
                updateButton.setEnabled(true);
            } else {
                updateButton.setEnabled(false);
                JOptionPane.showMessageDialog(this, "Member not found.");
            }
        }
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage());
    }
}
private void updateMember() {
    try {
        int id = Integer.parseInt(idField.getText().trim());
        String name = nameField.getText().trim();
        int age = Integer.parseInt(ageField.getText().trim());
        String gender = (String) genderBox.getSelectedItem();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();

        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        Date joinDate = Date.valueOf(joinDateField.getText().trim());
        Date expiryDate = Date.valueOf(expiryDateField.getText().trim());

        String sql = "UPDATE members SET member_name=?, age=?, gender=?, "
                + "phone=?, address=?, join_date=?, expiry_date=? WHERE member_id=?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, gender);
            ps.setString(4, phone);
            ps.setString(5, address);
            ps.setDate(6, joinDate);
            ps.setDate(7, expiryDate);
            ps.setInt(8, id);

            if (ps.executeUpdate() > 0) {
                if (onMemberUpdated != null) onMemberUpdated.run();
                JOptionPane.showMessageDialog(this, "Member updated successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Member ID not found.");
            }
        }
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "ID and Age must be numbers.");
    } catch (IllegalArgumentException ex) {
        JOptionPane.showMessageDialog(this, "Enter dates as YYYY-MM-DD.");
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage());
    }
}

private void clearFields() {
    idField.setText("");
    nameField.setText("");
    ageField.setText("");
    phoneField.setText("");
    addressField.setText("");
    joinDateField.setText("");
    expiryDateField.setText("");
    genderBox.setSelectedIndex(0);
    updateButton.setEnabled(false);
}

private void addFormRow(JPanel panel, String label, JComponent field) {
    JLabel lbl = new JLabel(label);
    lbl.setFont(new Font("Arial", Font.BOLD, 14));
    lbl.setForeground(Color.WHITE);

    field.setFont(new Font("Arial", Font.PLAIN, 14));

    if (field instanceof JTextField) {
        field.setBackground(new Color(38, 50, 72));
        field.setForeground(Color.WHITE);
        ((JTextField) field).setCaretColor(Color.WHITE);
    }

    panel.add(lbl);
    panel.add(field);
}
private Connection getConnection() throws SQLException {
    return DriverManager.getConnection(
        "jdbc:mysql://localhost:3306/gym_management",
        "root",
        "root"
    );
}
private void styleButton(JButton button, Color color) {
    button.setFont(new Font("Arial", Font.BOLD, 13));
    button.setForeground(Color.WHITE);
    button.setBackground(color);
    button.setFocusPainted(false);
    button.setBorderPainted(false);
    button.setOpaque(true);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
}
    public static void main(String[] args) {
        SwingUtilities.invokeLater(UpdateMemberForm::new);
    }
}
