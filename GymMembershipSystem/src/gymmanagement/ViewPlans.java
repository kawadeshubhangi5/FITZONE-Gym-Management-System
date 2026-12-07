package gymmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class ViewPlans {

	public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/gym_management";
        String username = "root";
        String password = "root";

        String sql = "SELECT * FROM plans";

        try (Connection con = DriverManager.getConnection(url, username, password);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n===== MEMBERSHIP PLANS =====");

            while (rs.next()) {
                System.out.println("Plan ID: " + rs.getInt("plan_id"));
                System.out.println("Plan Name: " + rs.getString("plan_name"));
                System.out.println("Duration: " + rs.getInt("duration_months") + " months");
                System.out.println("Fee: Rs. " + rs.getBigDecimal("fee"));
                System.out.println("----------------------------");
            }

        } catch (Exception e) {
            System.out.println("Error viewing plans!");
            e.printStackTrace();
        }
    }

}
