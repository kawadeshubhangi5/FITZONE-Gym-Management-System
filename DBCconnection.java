package jspm;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBCconnection {
	
    static String URL = "jdbc:mysql://localhost:3306/gym_management";
    static String USER = "root";
    static String PASSWORD = "root";
    
    
    public static Connection getConnection()
            throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD );
    }

    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            System.out.println("MySQL Connected Successfully!" );
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
