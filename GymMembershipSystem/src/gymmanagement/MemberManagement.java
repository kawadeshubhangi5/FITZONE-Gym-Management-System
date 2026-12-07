package gymmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class MemberManagement {

    public static void main(String[] args) {

        String url =
            "jdbc:mysql://localhost:3306/gym_management";
        String username = "root";
        String password = "root";

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Member Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Age: ");
        int age = Integer.parseInt(sc.nextLine());

        System.out.print("Enter Gender: ");
        String gender = sc.nextLine();

        System.out.print("Enter Phone Number: ");
        String phone = sc.nextLine();

        System.out.print("Enter Address: ");
        String address = sc.nextLine();

        System.out.print("Enter Join Date (YYYY-MM-DD): ");
        String joinDate = sc.nextLine();

        System.out.print("Enter Expiry Date (YYYY-MM-DD): ");
        String expiryDate = sc.nextLine();

        String sql = "INSERT INTO members "
            + "(member_name, age, gender, phone, address, "
            + "join_date, expiry_date) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DriverManager.getConnection(
                    url, username, password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, gender);
            ps.setString(4, phone);
            ps.setString(5, address);
            ps.setString(6, joinDate);
            ps.setString(7, expiryDate);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println(
                    "Member Added Successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Error adding member!");
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            System.out.println(
                "Invalid age. Please enter a number.");
        }
    }
}
