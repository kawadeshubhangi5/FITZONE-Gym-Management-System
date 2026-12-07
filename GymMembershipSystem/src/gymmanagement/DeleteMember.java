package gymmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Scanner;

public class DeleteMember {
	
	public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/gym_management";
        String username = "root";
        String password = "root";

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Member ID to Delete: ");
        int id = Integer.parseInt(sc.nextLine());

        System.out.print(
            "Are you sure you want to delete? (yes/no): ");
        String confirm = sc.nextLine();

        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("Delete Cancelled!");
            sc.close();
            return;
        }

        String sql =
            "DELETE FROM members WHERE member_id = ?";

        try (Connection con = DriverManager.getConnection(
                    url, username, password);
        		
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println(
                    "Member Deleted Successfully!");
            } else {
                System.out.println("Member ID Not Found!");
            }

        } catch (Exception e) {
            System.out.println("Error deleting member!");
            e.printStackTrace();
        }
    }
}
