package urlshortener;

import java.sql.Connection;
import java.sql.DriverManager;

public class TestConnection {

    public static void main(String[] args) {

        try {
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/url_db",
                "root",
                "spiderman@123"
            );

            System.out.println("CONNECTED SUCCESSFULLY!");

        } catch (Exception e) {
            System.out.println("ERROR: " + e);
        }
    }
}
