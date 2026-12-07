package gymmanagement;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

public class GymDashboard extends JFrame {
	private JPanel cards;
	
	public GymDashboard() {

        setTitle("Gym Membership Management System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header

     // Header
     JPanel header = new JPanel(new BorderLayout());
     header.setBackground(new Color(18, 25, 45));
     header.setBorder(BorderFactory.createEmptyBorder(22, 25, 22, 25));

     JLabel title = new JLabel("FITZONE");
     title.setForeground(new Color(255, 145, 45));
     title.setFont(new Font("Arial", Font.BOLD, 30));

     JLabel headerSubtitle = new JLabel("GYM MEMBERSHIP MANAGEMENT");
     headerSubtitle.setForeground(new Color(255, 145, 45));
     headerSubtitle.setFont(new Font("Arial", Font.BOLD, 17));

     JPanel headerText = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
     headerText.setBackground(new Color(18, 25, 45));
     headerText.add(title);
     headerText.add(headerSubtitle);

     header.add(headerText, BorderLayout.WEST);
     add(header, BorderLayout.NORTH);

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(8, 1, 8, 8));
        sidebar.setBackground(new Color(25, 35, 55));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));

        String[] menuItems = {
            "Dashboard",
            "Members",
            "Membership Plans",
            "Payments",
            "Trainers",
            "Payment History",
            "Attendance",
            "Logout"
        };

        for (String item : menuItems) {
        	JButton button = new JButton(item);

        	button.setFont(new Font("Arial", Font.BOLD, 14));
        	button.setForeground(Color.WHITE);
        	button.setBackground(new Color(38, 52, 75));
        	
        	button.setFocusPainted(false);
        	button.setBorderPainted(false);
        	button.setOpaque(true);
        	button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        	button.addMouseListener(new java.awt.event.MouseAdapter() {
        	    public void mouseEntered(java.awt.event.MouseEvent e) {
        	        button.setBackground(new Color(255, 145, 45));
        	    }

        	    public void mouseExited(java.awt.event.MouseEvent e) {
        	        button.setBackground(new Color(45, 58, 80));
        	    }
        	});
        	button.setHorizontalAlignment(SwingConstants.LEFT);
        	button.setBorder(
        	    BorderFactory.createEmptyBorder(12, 15, 12, 10)
        	);

            if (item.equals("Logout")) {
                button.addActionListener(e -> {
                	    dispose();
                 	new AdminLogin();
                });
            }else {
                button.addActionListener(e -> {
                    if (item.equals("Members")) {
                    	String[] options = {
                    		    "Add Member",
                    		    "View Members",
                    		    "Update Member",
                    		    "Delete Member",
                    		    "Set Member Login",
                    		    "Cancel"
                    		};
                        int choice = JOptionPane.showOptionDialog(
                            this,
                            "Choose a Member Operation",
                            "Member Management",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            options,
                            options[0]
                        );
                        if (choice == 0) {
                            new AddMemberForm(this::refreshDashboard);

                        } else if (choice == 1) {
                            new ViewMembersForm();

                        } else if (choice == 2) {
                            new UpdateMemberForm(this::refreshDashboard);

                        } else if (choice == 3) {
                            new DeleteMemberForm(this::refreshDashboard);

                        } else if (choice == 4) {
                            new SetMemberLoginForm();
                        }
                        } else if (item.equals("Payments")) {
                            new PaymentForm(this::refreshDashboard);
                        }else if (item.equals("Membership Plans")) {
                        	    new MembershipPlansForm(this::refreshDashboard);
                        }else if (item.equals("Payment History")) {
                    	        String[] options = {
                    	        "View Payment History",
                    	        "Delete Payment",
                    	        "Cancel"
                    	    };
                    	        
                    	    int choice = JOptionPane.showOptionDialog(
                    	        this,
                    	        "Choose a Payment Operation",
                    	        "Payment Management",
                    	        JOptionPane.DEFAULT_OPTION,
                    	        JOptionPane.QUESTION_MESSAGE,
                    	        null,
                    	        options,
                    	        options[0]
                    	    );

                    	    if (choice == 0) {
                    	        new PaymentHistoryForm();
                    	    } else if (choice == 1) {
                    	        new DeletePaymentForm();
                    	      }
                        }else if (item.equals("Trainers")) {
                     	    new TrainersManagementForm(this::refreshDashboard).setVisible(true);
                     	
                        }else if (item.equals("Attendance")) {
                            new AttendanceManagementForm();

                        }else {
                             JOptionPane.showMessageDialog(
                                 this, item + " screen will be connected next."
                        );
                    }
                    });
            }

            sidebar.add(button);
        }

        add(sidebar, BorderLayout.WEST);

        // Dashboard content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(new Color(18, 25, 45));
        content.setBorder(
            BorderFactory.createEmptyBorder(35, 30, 30, 30)
        );

        JLabel welcome = new JLabel("Welcome to FitZone!");
        welcome.setForeground(new Color(255, 145, 45));
        welcome.setFont(new Font("Arial", Font.BOLD, 28));
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Gym Membership Management Dashboard");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitle.setForeground(new Color(210, 218, 230));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        cards = new JPanel(new GridLayout(0, 3, 15, 15));
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        cards.setBackground(new Color(18, 25, 45));
        cards.setBorder(BorderFactory.createEmptyBorder(25, 0, 20, 0));

        refreshDashboard();
        
        content.add(welcome);
        content.add(Box.createVerticalStrut(10));
        JButton refreshButton = new JButton("⟳ Refresh Dashboard");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 14));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setBackground(new Color(255, 145, 45));
        refreshButton.setFocusPainted(false);
        refreshButton.setBorder( BorderFactory.createEmptyBorder(10, 18, 10, 18));
        	refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        refreshButton.addActionListener(e -> refreshDashboard());
        
        content.add(Box.createVerticalStrut(15));
        content.add(refreshButton);
        content.add(Box.createVerticalStrut(5));
        
        content.add(subtitle);
        content.add(cards);

        JLabel note = new JLabel("Select a menu item to manage your gym.");
        note.setFont(new Font("Arial", Font.PLAIN, 15));
        note.setForeground(new Color(210, 218, 230));
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(note);

        content.setBorder(BorderFactory.createEmptyBorder(35, 30, 30, 30));
        add(content, BorderLayout.CENTER);

        setVisible(true);
    }
	
	private void refreshDashboard() {
	    cards.removeAll();

	    cards.add(createCard("TOTAL MEMBERS",
	            String.valueOf(getCount("members"))));

	    cards.add(createCard("MEMBERSHIP PLANS",
	            String.valueOf(getCount("plans"))));

	    cards.add(createCard("TOTAL TRAINERS",
	            String.valueOf(getCount("trainers"))));

	    cards.add(createCard("TOTAL AMOUNT COLLECTED",
	            getTotalAmount()));

	    cards.add(createCard("THIS MONTH'S COLLECTION",
	            getMonthlyCollection()));

	    cards.add(createCard("EXPIRING IN 7 DAYS",
	            getExpiringMembers()));

	    cards.revalidate();
	    cards.repaint();
	}
	
	private int getCount(String tableName) {
	    String[] allowedTables = {"members", "plans", "trainers"};
	    boolean valid = false;

	    for (String name : allowedTables) {
	        if (name.equals(tableName)) {
	            valid = true;
	            break;
	        }
	    }

	    if (!valid) {
	        return 0;
	    }

	    String url = "jdbc:mysql://localhost:3306/gym_management";
	    String user = "root";
	    String password = "root";

	    String sql = "SELECT COUNT(*) FROM " + tableName;

	    try (Connection con = DriverManager.getConnection(url, user, password);
	         Statement stmt = con.createStatement();
	         ResultSet rs = stmt.executeQuery(sql)) {

	        if (rs.next()) {
	            return rs.getInt(1);
	        }

	    } catch (SQLException ex) {
	        JOptionPane.showMessageDialog(this,
	            "Unable to load " + tableName + " count:\n" + ex.getMessage());
	    }

	    return 0;
	}
	
	private String getTotalAmount() {
	    String url = "jdbc:mysql://localhost:3306/gym_management";
	    String user = "root";
	    String password = "root";

	    String sql = "SELECT COALESCE(SUM(amount), 0) FROM payments";

	    try (Connection con = DriverManager.getConnection(url, user, password);
	         Statement stmt = con.createStatement();
	         ResultSet rs = stmt.executeQuery(sql)) {

	        if (rs.next()) {
	            return "₹" + rs.getBigDecimal(1).toPlainString();
	        }

	    } catch (SQLException ex) {
	        JOptionPane.showMessageDialog(this,
	            "Unable to load total amount:\\n" + ex.getMessage());
	    }

	    return "₹0.00";
	}
	
	private String getMonthlyCollection() {
	    String url = "jdbc:mysql://localhost:3306/gym_management";
	    String user = "root";
	    String password = "root";

	    String sql = "SELECT COALESCE(SUM(amount), 0) FROM payments " +
	                 "WHERE YEAR(payment_date) = YEAR(CURDATE()) " +
	                 "AND MONTH(payment_date) = MONTH(CURDATE())";

	    try (Connection con = DriverManager.getConnection(url, user, password);
	         Statement stmt = con.createStatement();
	         ResultSet rs = stmt.executeQuery(sql)) {

	        if (rs.next()) {
	            return "₹" + rs.getBigDecimal(1).toPlainString();
	        }

	    } catch (SQLException ex) {
	        JOptionPane.showMessageDialog(this,
	            "Unable to load monthly collection:\n" + ex.getMessage());
	    }

	    return "₹0.00";
	}
	
	private String getExpiringMembers() {
	    String url = "jdbc:mysql://localhost:3306/gym_management";
	    String user = "root";
	    String password = "root";

	    String sql = "SELECT COUNT(*) FROM members " +
	                 "WHERE expiry_date BETWEEN CURDATE() " +
	                 "AND DATE_ADD(CURDATE(), INTERVAL 7 DAY)";

	    try (Connection con = DriverManager.getConnection(url, user, password);
	         Statement stmt = con.createStatement();
	         ResultSet rs = stmt.executeQuery(sql)) {

	        if (rs.next()) {
	            return String.valueOf(rs.getInt(1));
	        }

	    } catch (SQLException ex) {
	        JOptionPane.showMessageDialog(this,
	            "Unable to load expiry alerts:\n" + ex.getMessage());
	    }

	    return "0";
	}
	


private JPanel createCard(String heading, String value) {

    JPanel card = new JPanel();
    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    card.setBackground(new Color(38, 50, 72));
    card.setOpaque(true);

    card.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(65, 82, 110), 1
            ),
            BorderFactory.createEmptyBorder(22, 18, 22, 18)
        )
    );

    JLabel headingLabel = new JLabel(heading);
    headingLabel.setFont(new Font("Arial", Font.BOLD, 13));
    headingLabel.setForeground(new Color(210, 218, 230));
    headingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel valueLabel = new JLabel(value);
    valueLabel.setName(heading);
    valueLabel.setFont(new Font("Arial", Font.BOLD, 26));
    valueLabel.setForeground(new Color(255, 145, 45));
    valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    card.add(headingLabel);
    card.add(Box.createVerticalStrut(18));
    card.add(valueLabel);

    return card;
}
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WelcomePage());
    }
}
