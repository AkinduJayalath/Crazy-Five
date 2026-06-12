package models;

public class DeliveryAgent {
    private int agentId;
    private String name;
    private String phone;
    private String vehicleNo;
    private String email;
    private boolean available;

    public DeliveryAgent(String name, String phone, String vehicleNo, String email) {
        this.name = name;
        this.phone = phone;
        this.vehicleNo = vehicleNo;
        this.email = email;
        this.available = true;
    }

    public DeliveryAgent(int agentId, String name, String phone, String vehicleNo, String email, boolean available) {
        this.agentId = agentId;
        this.name = name;
        this.phone = phone;
        this.vehicleNo = vehicleNo;
        this.email = email;
        this.available = available;
    }

    public int getAgentId() { return agentId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getVehicleNo() { return vehicleNo; }
    public String getEmail() { return email; }
    public boolean isAvailable() { return available; }

    public void setAgentId(int agentId) { this.agentId = agentId; }
    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setVehicleNo(String vehicleNo) { this.vehicleNo = vehicleNo; }
    public void setEmail(String email) { this.email = email; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return agentId + " - " + name + " (" + vehicleNo + ")";
    }
}