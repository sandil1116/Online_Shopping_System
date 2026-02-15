package dao;

import db.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;          // ✅ needed for RETURN_GENERATED_KEYS
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    // ✅ CUSTOMER: Creates order + order_items from cart and clears cart (transaction)
    public int checkout(int userId, String paymentMethod) throws Exception {

        String totalSql =
                "SELECT COALESCE(SUM(c.qty * p.price),0) AS total " +
                "FROM cart_items c JOIN products p ON p.id=c.product_id " +
                "WHERE c.user_id=?";

        String insertOrderSql =
                "INSERT INTO orders(user_id, total, payment_method) VALUES(?,?,?)";

        String insertItemsSql =
                "INSERT INTO order_items(order_id, product_id, qty, price_each) " +
                "SELECT ?, c.product_id, c.qty, p.price " +
                "FROM cart_items c JOIN products p ON p.id=c.product_id " +
                "WHERE c.user_id=?";

        String clearCartSql = "DELETE FROM cart_items WHERE user_id=?";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            double total;
            try (PreparedStatement ps = con.prepareStatement(totalSql)) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                total = rs.next() ? rs.getDouble("total") : 0;
            }

            if (total <= 0) {
                con.rollback();
                return -1;
            }

            int orderId;
            try (PreparedStatement ps = con.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId);
                ps.setDouble(2, total);
                ps.setString(3, paymentMethod);
                ps.executeUpdate();

                ResultSet keys = ps.getGeneratedKeys();
                if (!keys.next()) throw new Exception("Failed to create order.");
                orderId = keys.getInt(1);
            }

            try (PreparedStatement ps = con.prepareStatement(insertItemsSql)) {
                ps.setInt(1, orderId);
                ps.setInt(2, userId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = con.prepareStatement(clearCartSql)) {
                ps.setInt(1, userId);
                ps.executeUpdate();
            }

            con.commit();
            con.setAutoCommit(true);
            return orderId;

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    // ✅ ADMIN: View all orders (bills)
    public List<Object[]> getAllOrders() {
        List<Object[]> list = new ArrayList<>();

        String sql =
                "SELECT o.id, u.username, o.total, o.payment_method, o.created_at " +
                "FROM orders o JOIN users u ON u.id = o.user_id " +
                "ORDER BY o.id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getDouble("total"),
                        rs.getString("payment_method"),
                        rs.getString("created_at")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
