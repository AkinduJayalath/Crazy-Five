package dao;

import database.DatabaseConnection;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class ReportDAO {

    public double getMonthlyRevenue(int month, int year) {
        double revenue = 0;
        String query = "SELECT SUM(total_amount) as total FROM orders WHERE MONTH(order_date) = ? AND YEAR(order_date) = ? AND status = 'DELIVERED'";
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(query)) {
            pstmt.setInt(1, month);
            pstmt.setInt(2, year);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                revenue = rs.getDouble("total");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return revenue;
    }

    public Map<String, Integer> getTopProducts(int month, int year) {
        Map<String, Integer> topProducts = new HashMap<>();
        String query = "SELECT p.name, SUM(oi.quantity) as total_qty " +
                "FROM order_items oi " +
                "JOIN orders o ON oi.order_id = o.order_id " +
                "JOIN products p ON oi.product_id = p.product_id " +
                "WHERE MONTH(o.order_date) = ? AND YEAR(o.order_date) = ? " +
                "GROUP BY p.product_id " +
                "ORDER BY total_qty DESC LIMIT 5";
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(query)) {
            pstmt.setInt(1, month);
            pstmt.setInt(2, year);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                topProducts.put(rs.getString("name"), rs.getInt("total_qty"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return topProducts;
    }

    public int getTotalOrders(int month, int year) {
        int count = 0;
        String query = "SELECT COUNT(*) as total FROM orders WHERE MONTH(order_date) = ? AND YEAR(order_date) = ?";
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(query)) {
            pstmt.setInt(1, month);
            pstmt.setInt(2, year);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                count = rs.getInt("total");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return count;
    }
}