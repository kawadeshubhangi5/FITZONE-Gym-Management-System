package gymmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Scanner;

public class UpdateMember {

	public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/gym_management";
        String username = "root";
        String password = "root";

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Member ID to Update: ");
        int id = Integer.parseInt(sc.nextLine());
        
        System.out.print("Enter New Name: ");
        String name = sc.nextLine();

        System.out.print("Enter New Age: ");
        int age = Integer.parseInt(sc.nextLine());

        System.out.print("Enter New Gender: ");
        String gender = sc.nextLine();

        System.out.print("Enter New Phone: ");
        String phone = sc.nextLine();

        System.out.print("Enter New Address: ");
        String address = sc.nextLine();

        String sql = "UPDATE members SET "
            + "member_name = ?, age = ?, gender = ?, "
            + "phone = ?, address = ? "
            + "WHERE member_id = ?";

        try (Connection con = DriverManager.getConnection(
                    url, username, password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, gender);
            ps.setString(4, phone);
            ps.setString(5, address);
            ps.setInt(6, id);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println(
                    "Member Updated Successfully!");
            } else {
                System.out.println("Member ID Not Found!");
            }

        } catch (Exception e) {
            System.out.println("Error updating member!");
            e.printStackTrace();
        }
    }
}
