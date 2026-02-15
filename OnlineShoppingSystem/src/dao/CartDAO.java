package dao;

import db.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {

    public static class CartRow {
        public int productId;
        public String name;
        public String category;
        public double price;
        public int qty;
        public double lineTotal;

        public CartRow(int productId, String name, String category, double price, int qty) {
            this.productId = productId;
            this.name = name;
            this.category = category;
            this.price = price;
            this.qty = qty;
            this.lineTotal = price * qty;
        }
    }

    public boolean addToCart(int userId, int productId, int qty) {
        String sql =
                "INSERT INTO cart_items(user_id, product_id, qty) VALUES(?,?,?) " +
                "ON DUPLICATE KEY UPDATE qty = qty + VALUES(qty)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ps.setInt(3, qty);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<CartRow> getCartItems(int userId) {
        List<CartRow> rows = new ArrayList<>();
        String sql =
                "SELECT c.product_id, p.name, p.category, p.price, c.qty " +
                "FROM cart_items c JOIN products p ON p.id=c.product_id " +
                "WHERE c.user_id=? ORDER BY p.id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rows.add(new CartRow(
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("qty")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rows;
    }

    public double getCartTotal(int userId) {
        String sql =
                "SELECT COALESCE(SUM(c.qty * p.price), 0) AS total " +
                "FROM cart_items c JOIN products p ON p.id=c.product_id " +
                "WHERE c.user_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getDouble("total") : 0;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
    
    public boolean updateQty(int userId, int productId, int newQty) {
    String sql = "UPDATE cart_items SET qty=? WHERE user_id=? AND product_id=?";
    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, newQty);
        ps.setInt(2, userId);
        ps.setInt(3, productId);
        return ps.executeUpdate() > 0;
    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}

public boolean removeItem(int userId, int productId) {
    String sql = "DELETE FROM cart_items WHERE user_id=? AND product_id=?";
    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, userId);
        ps.setInt(2, productId);
        return ps.executeUpdate() > 0;
    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}

public Integer getCurrentQty(int userId, int productId) {
    String sql = "SELECT qty FROM cart_items WHERE user_id=? AND product_id=?";
    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, userId);
        ps.setInt(2, productId);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) return rs.getInt("qty");
        return null;
    } catch (Exception e) {
        e.printStackTrace();
        return null;
    }
}


    public void clearCart(int userId) {
        String sql = "DELETE FROM cart_items WHERE user_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
