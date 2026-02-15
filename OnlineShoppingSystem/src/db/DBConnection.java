package db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    // If your MySQL uses port 3307, change 3306 -> 3307
    private static final String URL =
            "jdbc:mysql://localhost:3306/online_shop?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = ""; // XAMPP default is empty

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
