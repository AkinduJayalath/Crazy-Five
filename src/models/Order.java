package models;

import java.util.Date;
import java.util.List;

public class Order {
    private int orderId;
    private Client client;
    private Date orderDate;
    private double totalAmount;
    private String status;
    private DeliveryAgent agent;
    private List<OrderItem> items;

    public Order(int orderId, Client client, Date orderDate, double totalAmount, String status, DeliveryAgent agent, List<OrderItem> items) {
        this.orderId = orderId;
        this.client = client;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.status = status;
        this.agent = agent;
        this.items = items;
    }

    public int getOrderId() { return orderId; }
    public Client getClient() { return client; }
    public Date getOrderDate() { return orderDate; }
    public double getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
    public DeliveryAgent getAgent() { return agent; }
    public List<OrderItem> getItems() { return items; }

    public void setOrderId(int orderId) { this.orderId = orderId; }
    public void setClient(Client client) { this.client = client; }
    public void setOrderDate(Date orderDate) { this.orderDate = orderDate; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public void setStatus(String status) { this.status = status; }
    public void setAgent(DeliveryAgent agent) { this.agent = agent; }
    public void setItems(List<OrderItem> items) { this.items = items; }
}