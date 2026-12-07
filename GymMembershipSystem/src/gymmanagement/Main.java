package gymmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/gym_management";
        String username = "root";
        String password = "root";

        try (Connection con = DriverManager.getConnection(url, username, password)) 
        {

            System.out.println("MySQL Connected Successfully!");
            System.out.println("Gym Membership System is Ready!");

        } catch (SQLException e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}
