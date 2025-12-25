package stdmanagement;

import java.sql.Connection;

public class TestConnection {
    public static void main(String[] args) {
        Connection con = DBConnection.getConnection();

        if (con != null) {
            System.out.println("Database is connected!");
        } else {
            System.out.println("Connection failed!");
        }
    }
}

