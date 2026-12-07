package gymmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class ViewMembers {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/gym_management";
        String username = "root";
        String password = "root";

        String sql = "SELECT * FROM members";

        try (Connection con = DriverManager.getConnection(url, username, password);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("===== GYM MEMBERS =====");

            while (rs.next()) {
                System.out.println("--------------------------");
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
            }

        } catch (Exception e) {
            System.out.println("Error displaying members!");
            e.printStackTrace();
        }
    }
}

