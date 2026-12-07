package gymmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Scanner;

public class PaymentManagement {

	public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/gym_management";
        String username = "root";
        String password = "root";

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Member ID: ");
        int memberId = Integer.parseInt(sc.nextLine());

        System.out.print("Enter Payment Amount: ");
        double amount = Double.parseDouble(sc.nextLine());

        System.out.print("Enter Payment Date (YYYY-MM-DD): ");
        String paymentDate = sc.nextLine();

        System.out.print("Enter Valid Until (YYYY-MM-DD): ");
        String validUntil = sc.nextLine();

        System.out.print("Enter Payment Method (Cash/UPI/Card): ");
        String method = sc.nextLine();

        String sql = "INSERT INTO payments "
            + "(member_id, amount, payment_date, "
            + "valid_until, payment_method) "
            + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DriverManager.getConnection(
                    url, username, password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, memberId);
            ps.setDouble(2, amount);
            ps.setString(3, paymentDate);
            ps.setString(4, validUntil);
            ps.setString(5, method);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println(
                    "Payment Recorded Successfully!");
            }

        } catch (Exception e) {
            System.out.println("Error recording payment!");
            e.printStackTrace();
        }
    }
}
