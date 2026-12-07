package gymmanagement;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AddMemberForm extends JFrame {

    private JTextField nameField, ageField, phoneField;
    private JTextField addressField, joinDateField, expiryDateField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> genderBox;
    private JComboBox<String> planBox;
    private JComboBox<String> trainerBox;
    private Runnable onMemberSaved;

    public AddMemberForm() {
        this(null);
    }


public AddMemberForm(Runnable onMemberSaved) {
    this.onMemberSaved = onMemberSaved;

    setTitle("FITZONE - Add New Member");
    setSize(650, 700);
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setLayout(new BorderLayout());

    // Header
    JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER));
    header.setBackground(new Color(18, 25, 45));
    header.setBorder(BorderFactory.createEmptyBorder(18, 10, 18, 10));

    JLabel heading = new JLabel("ADD NEW MEMBER");
    heading.setFont(new Font("Arial", Font.BOLD, 23));
    heading.setForeground(new Color(255, 145, 45));

    header.add(heading);

    // Form Panel
    JPanel form = new JPanel(new GridLayout(12, 2, 12, 14));
    form.setBackground(new Color(18, 25, 45));
    form.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

    nameField = new JTextField();
    ageField = new JTextField();
    genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    planBox = new JComboBox<>();
    trainerBox = new JComboBox<>();

    loadPlansIntoComboBox();
    loadTrainersIntoComboBox();

    phoneField = new JTextField();
    addressField = new JTextField();
    usernameField = new JTextField();
    passwordField = new JPasswordField();

    joinDateField = new JTextField(java.time.LocalDate.now().toString());
    expiryDateField = new JTextField();

    joinDateField.setEditable(false);
    expiryDateField.setEditable(false);

    planBox.addActionListener(e -> calculateExpiryDate());

    calculateExpiryDate();

    // Input Fields
    JTextField[] fields = {
        nameField, ageField, phoneField, addressField,
        usernameField, joinDateField, expiryDateField
    };

    for (JTextField field : fields) {
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBackground(new Color(38, 50, 72));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(75, 90, 115)),
            BorderFactory.createEmptyBorder(7, 8, 7, 8)
        ));
    }

    passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
    passwordField.setBackground(new Color(38, 50, 72));
    passwordField.setForeground(Color.WHITE);
    passwordField.setCaretColor(Color.WHITE);
    passwordField.setBorder(BorderFactory.createLineBorder(
        new Color(75, 90, 115)
    ));

    JComboBox<?>[] combos = {genderBox, planBox, trainerBox};

    for (JComboBox<?> combo : combos) {
        combo.setFont(new Font("Arial", Font.PLAIN, 14));
        combo.setBackground(new Color(38, 50, 72));
        combo.setForeground(Color.WHITE);
    }

    // Labels
    String[] labels = {
        "Member Name:",
        "Age:",
        "Gender:",
        "Phone:",
        "Address:",
        "Username:",
        "Password:",
        "Join Date (YYYY-MM-DD):",
        "Expiry Date (YYYY-MM-DD):",
        "Membership Plan:",
        "Trainer:"
    };

    for (String text : labels) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(Color.WHITE);
        form.add(label);

        // Component will be added in the next sequence below
    }

    // Rebuild form with correct label-field order
    form.removeAll();

    form.add(createFormLabel("Member Name:"));
    form.add(nameField);

    form.add(createFormLabel("Age:"));
    form.add(ageField);

    form.add(createFormLabel("Gender:"));
    form.add(genderBox);

    form.add(createFormLabel("Phone:"));
    form.add(phoneField);

    form.add(createFormLabel("Address:"));
    form.add(addressField);

    form.add(createFormLabel("Username:"));
    form.add(usernameField);

    form.add(createFormLabel("Password:"));
    form.add(passwordField);

    form.add(createFormLabel("Join Date (YYYY-MM-DD):"));
    form.add(joinDateField);

    form.add(createFormLabel("Expiry Date (YYYY-MM-DD):"));
    form.add(expiryDateField);

    form.add(createFormLabel("Membership Plan:"));
    form.add(planBox);

    form.add(createFormLabel("Trainer:"));
    form.add(trainerBox);

    // Buttons
    JButton saveButton = new JButton("Save Member");
    JButton clearButton = new JButton("Clear Form");

    saveButton.setFont(new Font("Arial", Font.BOLD, 14));
    saveButton.setForeground(Color.WHITE);
    saveButton.setBackground(new Color(255, 145, 45));
    saveButton.setFocusPainted(false);
    saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

    clearButton.setFont(new Font("Arial", Font.BOLD, 14));
    clearButton.setForeground(Color.WHITE);
    clearButton.setBackground(new Color(55, 70, 95));
    clearButton.setFocusPainted(false);
    clearButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

    form.add(saveButton);
    form.add(clearButton);

    saveButton.addActionListener(e -> saveMember());
    clearButton.addActionListener(e -> clearForm());

    add(header, BorderLayout.NORTH);
    add(form, BorderLayout.CENTER);

    setVisible(true);
}

private JLabel createFormLabel(String text) {
    JLabel label = new JLabel(text);
    label.setFont(new Font("Arial", Font.BOLD, 14));
    label.setForeground(Color.WHITE);
    return label;
}

    private void loadPlansIntoComboBox() {
        String url = "jdbc:mysql://localhost:3306/gym_management";
        String username = "root";
        String password = "root";

        try (Connection con = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = con.prepareStatement(
                     "SELECT plan_id, plan_name FROM plans ORDER BY plan_id");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                planBox.addItem(
                    rs.getInt("plan_id") + " - " + rs.getString("plan_name")
                );
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not load plans: " + ex.getMessage());
        }
    }
    private void loadTrainersIntoComboBox() {
        String url = "jdbc:mysql://localhost:3306/gym_management";
        String username = "root";
        String password = "root";

        try (Connection con = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = con.prepareStatement(
                     "SELECT trainer_id, trainer_name FROM trainers ORDER BY trainer_id");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                trainerBox.addItem(
                    rs.getInt("trainer_id") + " - "
                    + rs.getString("trainer_name")
                );
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not load trainers: " + ex.getMessage());
        }
    }
    private void calculateExpiryDate() {
        try {
            String selectedPlan = (String) planBox.getSelectedItem();

            if (selectedPlan == null) {
                return;
            }

            int planId = Integer.parseInt(selectedPlan.split(" - ")[0]);

            String sql = "SELECT duration_months FROM plans WHERE plan_id = ?";

            try (Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/gym_management", "root", "root");
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, planId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int months = rs.getInt("duration_months");

                        java.time.LocalDate joinDate =
                                java.time.LocalDate.now();

                        java.time.LocalDate expiryDate =
                                joinDate.plusMonths(months);

                        joinDateField.setText(joinDate.toString());
                        expiryDateField.setText(expiryDate.toString());
                    }
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not calculate expiry date: " + ex.getMessage());
        }
    }
    
    private void saveMember() {
     	calculateExpiryDate();

        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String joinDate = joinDateField.getText().trim();
        String memberUsername = usernameField.getText().trim();
        String memberPassword = new String(passwordField.getPassword());
        String expiryDate = expiryDateField.getText().trim();
        String gender = (String) genderBox.getSelectedItem();

        if (name.isEmpty() || ageText.isEmpty()
                || phone.isEmpty() || address.isEmpty()
                || joinDate.isEmpty() || expiryDate.isEmpty()
                || memberUsername.isEmpty() || memberPassword.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill all required fields.");
            return;
        }
        try (Connection checkCon =DriverManager.getConnection("jdbc:mysql://localhost:3306/gym_management", "root", "root");
        		PreparedStatement check = checkCon.prepareStatement(
        	             "SELECT member_id FROM members WHERE username = ?")) {

        	    check.setString(1, memberUsername);

        	    try (ResultSet rs = check.executeQuery()) {
        	        if (rs.next()) {
        	            JOptionPane.showMessageDialog(this,
        	                    "Username already exists. Please choose another.");
        	            return;
        	        }
        	    }

        	} catch (SQLException ex) {
        	    JOptionPane.showMessageDialog(this,
        	            "Username check failed: " + ex.getMessage());
        	    return;
        	}

        try {
            int age = Integer.parseInt(ageText);

            if (age <= 0 || age > 120) {
                JOptionPane.showMessageDialog(
                        this, "Please enter a valid age.");
                return;
            }

            Date.valueOf(joinDate);
            Date.valueOf(expiryDate);

            if (Date.valueOf(expiryDate).before(Date.valueOf(joinDate))) {
                JOptionPane.showMessageDialog(
                        this, "Expiry date cannot be before join date.");
                return;
            }

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this, "Check the age and dates. Use YYYY-MM-DD.");
            return;
        }

        String url = "jdbc:mysql://localhost:3306/gym_management";
        String username = "root";
        String password = "root";

        String sql = "INSERT INTO members "
                + "(member_name, age, gender, phone, address, "
                + "plan_id, trainer_id, join_date, expiry_date, username, password) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String selectedPlan = (String) planBox.getSelectedItem();
        String selectedTrainer = (String) trainerBox.getSelectedItem();

        if (selectedPlan == null || selectedTrainer == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a Membership Plan and Trainer.");
            return;
        }

        int planId = Integer.parseInt(selectedPlan.split(" - ")[0]);
        int trainerId = Integer.parseInt(selectedTrainer.split(" - ")[0]);

        try (Connection con =
                     DriverManager.getConnection(url, username, password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, Integer.parseInt(ageText));
            ps.setString(3, gender);
            ps.setString(4, phone);
            ps.setString(5, address);
            ps.setInt(6, planId);
            ps.setInt(7, trainerId);
            ps.setDate(8, Date.valueOf(joinDate));
            ps.setDate(9, Date.valueOf(expiryDate));
            ps.setString(10, memberUsername);
            ps.setString(11, hashPassword(memberPassword));

            ps.executeUpdate();
            if (onMemberSaved != null) {
                onMemberSaved.run();
            }
            JOptionPane.showMessageDialog(
                    this, "Member added successfully!");

            clearForm();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this, "Could not save member: " + ex.getMessage());
        }
    }

    private void clearForm() {
        nameField.setText("");
        ageField.setText("");
        phoneField.setText("");
        addressField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        joinDateField.setText(java.time.LocalDate.now().toString());
        calculateExpiryDate();
        genderBox.setSelectedIndex(0);
    }
    
    private String hashPassword(String password) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);

            KeySpec spec = new PBEKeySpec(
                    password.toCharArray(), salt, 65536, 256);

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return Base64.getEncoder().encodeToString(salt) + ":"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (Exception ex) {
            throw new RuntimeException("Password hashing failed.", ex);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AddMemberForm::new);
    }
}