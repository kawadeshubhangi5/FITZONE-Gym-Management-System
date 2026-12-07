package gymmanagement;

import javax.swing.*;
import java.awt.*;

public class WelcomePage extends JFrame {

    public WelcomePage() {

        setTitle("FitZone - Welcome");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(20, 30, 48));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 60, 50, 60));

        JLabel title = new JLabel("FITZONE");
        title.setFont(new Font("Arial", Font.BOLD, 38));
        title.setForeground(new Color(255, 145, 45));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("GYM MEMBERSHIP MANAGEMENT");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitle.setForeground(Color.WHITE);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton adminButton = new JButton("Admin Login");
        JButton memberButton = new JButton("Member Login");

        adminButton.setFont(new Font("Arial", Font.BOLD, 16));
        memberButton.setFont(new Font("Arial", Font.BOLD, 16));

        adminButton.setMaximumSize(new Dimension(220, 45));
        memberButton.setMaximumSize(new Dimension(220, 45));

        adminButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        memberButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        adminButton.addActionListener(e -> {
            new AdminLogin();
            dispose();
        });

        memberButton.addActionListener(e -> {
            new MemberLogin();
            dispose();
        });

        panel.add(title);
        panel.add(Box.createVerticalStrut(10));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(45));
        panel.add(adminButton);
        panel.add(Box.createVerticalStrut(15));
        panel.add(memberButton);

        add(panel);
        setVisible(true);
    }
}