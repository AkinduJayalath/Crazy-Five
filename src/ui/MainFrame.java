package ui;

import dao.ProductDAO;
import dao.DeliveryAgentDAO;
import models.Product;
import models.DeliveryAgent;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    private ProductDAO productDAO;
    private DeliveryAgentDAO agentDAO;

    public MainFrame() {
        productDAO = new ProductDAO();
        agentDAO = new DeliveryAgentDAO();

        setTitle("GreenLoop - Eco-Friendly Packaging Supply System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);

        // Menu Bar
        JMenuBar menuBar = new JMenuBar();

        // Task 1: Product Menu
        JMenu productMenu = new JMenu("Products");
        JMenuItem productItem = new JMenuItem("Manage Products");
        productItem.addActionListener(e -> new ProductUI(this).setVisible(true));
        productMenu.add(productItem);

        // Task 2: Client Menu
        JMenu clientMenu = new JMenu("Clients");
        JMenuItem clientItem = new JMenuItem("Manage Clients");
        clientItem.addActionListener(e -> new ClientUI(this).setVisible(true));
        clientMenu.add(clientItem);

        // Task 3: Inventory Menu
        JMenu inventoryMenu = new JMenu("Inventory");
        JMenuItem stockItem = new JMenuItem("Stock Management");
        stockItem.addActionListener(e -> new ProductUI(this).setVisible(true));
        JMenuItem lowStockItem = new JMenuItem("Low Stock Alerts");
        lowStockItem.addActionListener(e -> showLowStockAlert());
        inventoryMenu.add(stockItem);
        inventoryMenu.add(lowStockItem);

        // Task 4: Delivery Agent Menu
        JMenu deliveryMenu = new JMenu("Delivery Agents");
        JMenuItem agentItem = new JMenuItem("Manage Agents");
        agentItem.addActionListener(e -> new DeliveryAgentUI(this).setVisible(true));
        deliveryMenu.add(agentItem);

        // Task 5 & 6: Order Menu
        JMenu orderMenu = new JMenu("Orders");
        JMenuItem newOrderItem = new JMenuItem("New Order");
        newOrderItem.addActionListener(e -> new OrderUI(this).setVisible(true));
        JMenuItem viewOrdersItem = new JMenuItem("View Orders");
        viewOrdersItem.addActionListener(e -> new OrderUI(this).setVisible(true));
        orderMenu.add(newOrderItem);
        orderMenu.add(viewOrdersItem);

        // Task 7: Report Menu
        JMenu reportMenu = new JMenu("Reports");
        JMenuItem reportItem = new JMenuItem("Monthly Sales Report");
        reportItem.addActionListener(e -> new ReportUI(this).setVisible(true));
        reportMenu.add(reportItem);

        // Add all menus to bar
        menuBar.add(productMenu);
        menuBar.add(clientMenu);
        menuBar.add(inventoryMenu);
        menuBar.add(deliveryMenu);
        menuBar.add(orderMenu);
        menuBar.add(reportMenu);

        setJMenuBar(menuBar);

        // Tabbed Pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Products", createProductPanel());
        tabbedPane.addTab("Inventory", createInventoryPanel());
        tabbedPane.addTab("Delivery Agents", createAgentPanel());

        add(tabbedPane, BorderLayout.CENTER);

        // Status Bar
        JLabel statusBar = new JLabel(" Ready | GreenLoop System Running | Database: Connected", JLabel.LEFT);
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        add(statusBar, BorderLayout.SOUTH);
    }

    private JPanel createProductPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"ID", "Name", "Description", "Price", "Eco Rating", "Quantity", "Reorder Level"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);

        loadProductsToTable(model);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadProductsToTable(model));

        JButton addBtn = new JButton("Add Product");
        addBtn.addActionListener(e -> new ProductUI(this).setVisible(true));

        JPanel btnPanel = new JPanel();
        btnPanel.add(addBtn);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadProductsToTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Product p : productDAO.getAllProducts()) {
            model.addRow(new Object[]{p.getProductId(), p.getName(), p.getDescription(),
                    p.getPrice(), p.getEcoRating(), p.getQuantityOnHand(), p.getReorderLevel()});
        }
    }

    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("STOCK IN MANAGEMENT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Select Product:"), gbc);
        gbc.gridx = 1;
        JComboBox<Product> productCombo = new JComboBox<>();
        loadProductCombo(productCombo);
        panel.add(productCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Quantity to Add:"), gbc);
        gbc.gridx = 1;
        JTextField qtyField = new JTextField(10);
        panel.add(qtyField, gbc);

        gbc.gridy = 3;
        JButton stockInBtn = new JButton("Add Stock");
        stockInBtn.setBackground(new Color(0, 150, 0));
        stockInBtn.setForeground(Color.WHITE);
        stockInBtn.addActionListener(e -> {
            Product p = (Product) productCombo.getSelectedItem();
            if (p != null) {
                try {
                    int qty = Integer.parseInt(qtyField.getText());
                    if (qty > 0) {
                        if (productDAO.stockIn(p.getProductId(), qty)) {
                            JOptionPane.showMessageDialog(panel, "Stock Added Successfully!\n" +
                                    p.getName() + " +" + qty);
                            qtyField.setText("");
                            loadProductCombo(productCombo);
                            loadProductsToTable((DefaultTableModel) ((JTable) ((JPanel) panel.getParent()).getComponent(0)).getModel());
                        } else {
                            JOptionPane.showMessageDialog(panel, "Stock In Failed!");
                        }
                    } else {
                        JOptionPane.showMessageDialog(panel, "Enter positive quantity!");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(panel, "Enter valid quantity!");
                }
            }
        });
        panel.add(stockInBtn, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel infoLabel = new JLabel("Tip: Check 'Low Stock Alerts' from Inventory menu");
        infoLabel.setForeground(Color.BLUE);
        panel.add(infoLabel, gbc);

        return panel;
    }

    private void loadProductCombo(JComboBox<Product> combo) {
        combo.removeAllItems();
        for (Product p : productDAO.getAllProducts()) {
            combo.addItem(p);
        }
    }

    private JPanel createAgentPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"ID", "Name", "Phone", "Vehicle No", "Email", "Available"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);

        loadAgentsToTable(model);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();

        JButton addBtn = new JButton("Add Agent");
        addBtn.addActionListener(e -> new DeliveryAgentUI(this).setVisible(true));

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadAgentsToTable(model));

        btnPanel.add(addBtn);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadAgentsToTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (DeliveryAgent a : agentDAO.getAllAgents()) {
            model.addRow(new Object[]{a.getAgentId(), a.getName(), a.getPhone(),
                    a.getVehicleNo(), a.getEmail(), a.isAvailable() ? "Yes" : "No"});
        }
    }

    private void showLowStockAlert() {
        List<Product> lowStock = productDAO.getLowStockProducts();
        if (lowStock.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No low stock products!", "Low Stock Alert", JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder msg = new StringBuilder("LOW STOCK ALERT\n\n");
            for (Product p : lowStock) {
                msg.append("• ").append(p.getName()).append(" - Only ").append(p.getQuantityOnHand()).append(" left!\n");
            }
            JOptionPane.showMessageDialog(this, msg.toString(), "Low Stock Alert", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Check database connection
        if (database.DatabaseConnection.getConnection() == null) {
            JOptionPane.showMessageDialog(null, "Cannot connect to database!\nPlease check:\n1. MySQL is running\n2. Password is correct", "Database Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}