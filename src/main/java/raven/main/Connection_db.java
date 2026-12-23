package raven.main;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.sql.Statement;
import java.sql.Connection;

public class Connection_db {

    public static void main(String[] args) throws SQLException {
        Connection connect = null;
        Statement s = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
    String myUrl = raven.main.Db.URL;
    connect = DriverManager.getConnection(myUrl, raven.main.Db.USER, raven.main.Db.PASSWORD);

     s = connect.createStatement();
    if (connect != null) {
        System.out.println("Database connected successfully.");
    } else {
        System.out.println("Failed to connect.");
    }

        } catch (ClassNotFoundException ex) {
            Logger.getLogger(Connection_db.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException ex) {
            Logger.getLogger(Connection_db.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
