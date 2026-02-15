package dao;

import db.DBConnection;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    public User login(String username, String password) {
        String sql = "SELECT id, username, role FROM users WHERE username=? AND password=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(rs.getInt("id"), rs.getString("username"), rs.getString("role"));
            }
            return null;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public boolean registerCustomer(String username, String password) {

    String sql = "INSERT INTO users(username, password, role) VALUES(?, ?, 'CUSTOMER')";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, username);
        ps.setString(2, password);
        ps.executeUpdate();
        return true;

    } catch (Exception e) {
        // Most likely duplicate username
        return false;
    }
}

}
