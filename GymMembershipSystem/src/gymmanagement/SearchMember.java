package gymmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class SearchMember {

	public static void main(String[] args) {

        String url =
            "jdbc:mysql://localhost:3306/gym_management";
        String username = "root";
        String password = "root";

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Member ID to Search: ");
        int id = Integer.parseInt(sc.nextLine());

        String sql = "SELECT * FROM members WHERE member_id = ?";

        try (Connection con = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\n===== MEMBER DETAILS =====");
                    System.out.println("Member ID: "
                        + rs.getInt("member_id"));
                    System.out.println("Name: "
                        + rs.getString("member_name"));
                    System.out.println("Age: "
                        + rs.getInt("age"));
                    System.out.println("Gender: "
                        + rs.getString("gender"));
                    System.out.println("Phone: "
                        + rs.getString("phone"));
                    System.out.println("Address: "
                        + rs.getString("address"));
                    System.out.println("Join Date: "
                        + rs.getDate("join_date"));
                    System.out.println("Expiry Date: "
                        + rs.getDate("expiry_date"));
                } else {
                    System.out.println("Member Not Found!");
                }
            }

        } catch (Exception e) {
            System.out.println("Error searching member!");
            e.printStackTrace();
        }
    }
}
