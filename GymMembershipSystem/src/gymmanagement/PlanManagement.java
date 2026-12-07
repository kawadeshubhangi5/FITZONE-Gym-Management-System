package gymmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Scanner;

public class PlanManagement {

	public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/gym_management";
        String username = "root";
        String password = "root";

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Plan Name: ");
        String planName = sc.nextLine();

        System.out.print("Enter Duration (months): ");
        int duration = Integer.parseInt(sc.nextLine());

        System.out.print("Enter Plan Fee: ");
        double fee = Double.parseDouble(sc.nextLine());

        String sql = "INSERT INTO plans "
                + "(plan_name, duration_months, fee) "
                + "VALUES (?, ?, ?)";

        try (Connection con =
                     DriverManager.getConnection(url, username, password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, planName);
            ps.setInt(2, duration);
            ps.setDouble(3, fee);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("Membership Plan Added Successfully!");
            }

        } catch (Exception e) {
            System.out.println("Error adding membership plan!");
            e.printStackTrace();
        }
    }
}
