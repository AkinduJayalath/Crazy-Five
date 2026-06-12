package ui;

import dao.*;
import models.*;
import utils.EmailUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class OrderUI extends JDialog {
    private ClientDAO clientDAO;
    private ProductDAO productDAO;
    private OrderDAO orderDAO;
    private DeliveryAgentDAO agentDAO;

    private List<OrderItem> cart;
    private DefaultTableModel cartModel;
    private JLabel totalLabel;
    private JComboBox<Client> clientCombo;
    private JComboBox<Product> productCombo;
    private JSpinner qtySpinner;
    private JTable cartTable;

    public OrderUI(JFrame parent) {
        super(parent, "Order Management", true);
        clientDAO = new ClientDAO();
        productDAO = new ProductDAO();
        orderDAO = new OrderDAO();
        agentDAO = new DeliveryAgentDAO();
        cart = new ArrayList<>();

        setSize(1000, 700);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("New Order", createNewOrderPanel());
        tabs.addTab("View Orders", createViewOrdersPanel());
        tabs.addTab("Assign Delivery", createAssignDeliveryPanel());

        add(tabs);
    }

    private JPanel createNewOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel topPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        topPanel.setBorder(BorderFactory.createTitledBorder("Client Information"));

        clientCombo = new JComboBox<>();
        loadClients();
        topPanel.add(new JLabel("Select Client:"));
        topPanel.add(clientCombo);

        JButton addClientBtn = new JButton("Add New Client");
        addClientBtn.addActionListener(e -> new ClientUI((JFrame) getParent()).setVisible(true));
        topPanel.add(new JLabel(""));
        topPanel.add(addClientBtn);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Add Products"));

        JPanel productPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        productCombo = new JComboBox<>();
        loadProducts();
        productPanel.add(new JLabel("Product:"));
        productPanel.add(productCombo);
        productPanel.add(new JLabel("Quantity:"));
        qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        productPanel.add(qtySpinner);

        JButton addBtn = new JButton("Add to Cart");
        addBtn.addActionListener(e -> addToCart());
        productPanel.add(addBtn);

        centerPanel.add(productPanel, BorderLayout.NORTH);

        String[] cols = {"Product ID", "Name", "Quantity", "Price", "Subtotal"};
        cartModel = new DefaultTableModel(cols, 0);
        cartTable = new JTable(cartModel);
        centerPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        totalLabel = new JLabel("Total: Rs. 0.00", JLabel.RIGHT);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JButton placeOrderBtn = new JButton("Place Order");
        placeOrderBtn.addActionListener(e -> placeOrder());

        JPanel totalPanel = new JPanel();
        totalPanel.add(totalLabel);
        totalPanel.add(placeOrderBtn);
        bottomPanel.add(totalPanel, BorderLayout.EAST);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadClients() {
        clientCombo.removeAllItems();
        for (Client c : clientDAO.getAllClients()) {
            clientCombo.addItem(c);
        }
    }

    private void loadProducts() {
        productCombo.removeAllItems();
        for (Product p : productDAO.getAllProducts()) {
            if (p.getQuantityOnHand() > 0) {
                productCombo.addItem(p);
            }
        }
    }

    private void addToCart() {
        Product p = (Product) productCombo.getSelectedItem();
        int qty = (int) qtySpinner.getValue();

        if (qty > p.getQuantityOnHand()) {
            JOptionPane.showMessageDialog(this, "Not enough stock! Available: " + p.getQuantityOnHand());
            return;
        }

        OrderItem existing = null;
        for (OrderItem item : cart) {
            if (item.getProduct().getProductId() == p.getProductId()) {
                existing = item;
                break;
            }
        }

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + qty);
        } else {
            cart.add(new OrderItem(p, qty, p.getPrice()));
        }

        updateCartTable();
    }

    private void updateCartTable() {
        cartModel.setRowCount(0);
        double total = 0;
        for (OrderItem item : cart) {
            cartModel.addRow(new Object[]{
                    item.getProduct().getProductId(),
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getPrice(),
                    item.getSubtotal()
            });
            total += item.getSubtotal();
        }
        totalLabel.setText("Total: Rs. " + total);
    }

    private double calculateTotal() {
        double total = 0;
        for (OrderItem item : cart) {
            total += item.getSubtotal();
        }
        return total;
    }

    private void placeOrder() {
        Client client = (Client) clientCombo.getSelectedItem();
        if (client == null) {
            JOptionPane.showMessageDialog(this, "Select a client!");
            return;
        }
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty!");
            return;
        }

        double total = calculateTotal();
        int orderId = orderDAO.createOrder(client, new Date(), cart);
        if (orderId != -1) {
            // Send email to client (Task 8)
            EmailUtil.sendOrderConfirmationEmail(client.getEmail(), client.getName(), orderId, total);

            JOptionPane.showMessageDialog(this, "Order placed successfully!\nOrder ID: " + orderId + "\nEmail sent to client!");
            cart.clear();
            updateCartTable();
            loadProducts();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to place order!");
        }
    }

    private JPanel createViewOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] cols = {"Order ID", "Client", "Date", "Total", "Status", "Agent"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);

        refreshOrders(model);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshOrders(model));

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(refreshBtn, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshOrders(DefaultTableModel model) {
        model.setRowCount(0);
        for (Order o : orderDAO.getAllOrders()) {
            model.addRow(new Object[]{
                    o.getOrderId(),
                    o.getClient().getName(),
                    o.getOrderDate(),
                    o.getTotalAmount(),
                    o.getStatus(),
                    o.getAgent() != null ? o.getAgent().getName() : "Not Assigned"
            });
        }
    }

    private JPanel createAssignDeliveryPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JComboBox<Order> orderCombo = new JComboBox<>();
        JComboBox<DeliveryAgent> agentCombo = new JComboBox<>();

        loadPendingOrders(orderCombo);
        loadAvailableAgents(agentCombo);

        JButton assignBtn = new JButton("Assign Delivery");
        assignBtn.addActionListener(e -> {
            Order order = (Order) orderCombo.getSelectedItem();
            DeliveryAgent agent = (DeliveryAgent) agentCombo.getSelectedItem();
            if (order != null && agent != null) {
                if (orderDAO.assignDeliveryAgent(order.getOrderId(), agent.getAgentId())) {
                    // Send email to agent (Task 9)
                    EmailUtil.sendNewAssignmentEmail(agent.getEmail(), agent.getName(),
                            order.getOrderId(), order.getClient().getAddress(), order.getClient().getPhone());

                    JOptionPane.showMessageDialog(panel, "Delivery Agent Assigned!\nEmail sent to agent!");
                    loadPendingOrders(orderCombo);
                } else {
                    JOptionPane.showMessageDialog(panel, "Assignment failed!");
                }
            }
        });

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> {
            loadPendingOrders(orderCombo);
            loadAvailableAgents(agentCombo);
        });

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Order:"), gbc);
        gbc.gridx = 1; panel.add(orderCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Delivery Agent:"), gbc);
        gbc.gridx = 1; panel.add(agentCombo, gbc);
        gbc.gridx = 1; gbc.gridy = 2; panel.add(assignBtn, gbc);
        gbc.gridy = 3; panel.add(refreshBtn, gbc);

        return panel;
    }

    private void loadPendingOrders(JComboBox<Order> combo) {
        combo.removeAllItems();
        for (Order o : orderDAO.getAllOrders()) {
            if (o.getStatus().equals("PENDING")) {
                combo.addItem(o);
            }
        }
    }

    private void loadAvailableAgents(JComboBox<DeliveryAgent> combo) {
        combo.removeAllItems();
        for (DeliveryAgent a : agentDAO.getAvailableAgents()) {
            combo.addItem(a);
        }
    }
}