package dao;

import database.DatabaseConnection;
import models.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class OrderDAO {

    private ProductDAO productDAO = new ProductDAO();
    private ClientDAO clientDAO = new ClientDAO();
    private DeliveryAgentDAO agentDAO = new DeliveryAgentDAO();

    public int createOrder(Client client, Date orderDate, List<OrderItem> items) {
        String orderQuery = "INSERT INTO orders (client_id, order_date, total_amount, status) VALUES (?, ?, ?, ?)";
        String itemQuery = "INSERT INTO order_items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";

        double total = 0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }

        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(orderQuery, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, client.getClientId());
            pstmt.setDate(2, new java.sql.Date(orderDate.getTime()));
            pstmt.setDouble(3, total);
            pstmt.setString(4, "PENDING");

            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();

            if (rs.next()) {
                int orderId = rs.getInt(1);

                for (OrderItem item : items) {
                    try (PreparedStatement pstmt2 = DatabaseConnection.getConnection().prepareStatement(itemQuery)) {
                        pstmt2.setInt(1, orderId);
                        pstmt2.setInt(2, item.getProduct().getProductId());
                        pstmt2.setInt(3, item.getQuantity());
                        pstmt2.setDouble(4, item.getPrice());
                        pstmt2.executeUpdate();

                        productDAO.stockOut(item.getProduct().getProductId(), item.getQuantity());
                    }
                }
                return orderId;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public boolean assignDeliveryAgent(int orderId, int agentId) {
        String query = "UPDATE orders SET agent_id = ?, status = 'DISPATCHED' WHERE order_id = ?";
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(query)) {
            pstmt.setInt(1, agentId);
            pstmt.setInt(2, orderId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String query = "SELECT * FROM orders ORDER BY order_id DESC";
        try (Statement stmt = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Client client = clientDAO.getClientById(rs.getInt("client_id"));
                DeliveryAgent agent = agentDAO.getAgentById(rs.getInt("agent_id"));
                orders.add(new Order(
                        rs.getInt("order_id"),
                        client,
                        rs.getDate("order_date"),
                        rs.getDouble("total_amount"),
                        rs.getString("status"),
                        agent,
                        getOrderItems(rs.getInt("order_id"))
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return orders;
    }

    private List<OrderItem> getOrderItems(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        String query = "SELECT * FROM order_items WHERE order_id = ?";
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(query)) {
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Product product = productDAO.getProductById(rs.getInt("product_id"));
                items.add(new OrderItem(
                        product,
                        rs.getInt("quantity"),
                        rs.getDouble("price")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return items;
    }
}