package dao;

import database.DatabaseConnection;
import models.DeliveryAgent;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DeliveryAgentDAO {

    public List<DeliveryAgent> getAllAgents() {
        List<DeliveryAgent> agents = new ArrayList<>();
        String query = "SELECT * FROM delivery_agents ORDER BY agent_id DESC";
        try (Statement stmt = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                agents.add(new DeliveryAgent(
                        rs.getInt("agent_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("vehicle_no"),
                        rs.getString("email"),
                        rs.getBoolean("is_available")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return agents;
    }

    public DeliveryAgent getAgentById(int agentId) {
        String query = "SELECT * FROM delivery_agents WHERE agent_id = ?";
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(query)) {
            pstmt.setInt(1, agentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new DeliveryAgent(
                        rs.getInt("agent_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("vehicle_no"),
                        rs.getString("email"),
                        rs.getBoolean("is_available")
                );
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean addAgent(DeliveryAgent agent) {
        String query = "INSERT INTO delivery_agents (name, phone, vehicle_no, email) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, agent.getName());
            pstmt.setString(2, agent.getPhone());
            pstmt.setString(3, agent.getVehicleNo());
            pstmt.setString(4, agent.getEmail());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateAgent(DeliveryAgent agent) {
        String query = "UPDATE delivery_agents SET name = ?, phone = ?, vehicle_no = ?, email = ? WHERE agent_id = ?";
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, agent.getName());
            pstmt.setString(2, agent.getPhone());
            pstmt.setString(3, agent.getVehicleNo());
            pstmt.setString(4, agent.getEmail());
            pstmt.setInt(5, agent.getAgentId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean deleteAgent(int agentId) {
        String query = "DELETE FROM delivery_agents WHERE agent_id = ?";
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(query)) {
            pstmt.setInt(1, agentId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public List<DeliveryAgent> getAvailableAgents() {
        List<DeliveryAgent> agents = new ArrayList<>();
        String query = "SELECT * FROM delivery_agents WHERE is_available = TRUE";
        try (Statement stmt = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                agents.add(new DeliveryAgent(
                        rs.getInt("agent_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("vehicle_no"),
                        rs.getString("email"),
                        rs.getBoolean("is_available")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return agents;
    }
}