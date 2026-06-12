package ui;

import dao.ProductDAO;
import models.Product;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductUI extends JDialog {
    private ProductDAO dao;
    private JTable table;
    private DefaultTableModel tableModel;

    public ProductUI(JFrame parent) {
        super(parent, "Product Management", true);
        dao = new ProductDAO();
        setSize(900, 500);
        setLocationRelativeTo(parent);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("All Products", createViewPanel());
        tabs.addTab("Stock In", createStockInPanel());
        tabs.addTab("Low Stock Alerts", createLowStockPanel());

        add(tabs);
    }

    private JPanel createViewPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"ID", "Name", "Description", "Price", "Eco Rating", "Qty", "Reorder"};
        tableModel = new DefaultTableModel(cols, 0);
        table = new JTable(tableModel);
        loadData();

        JButton addBtn = new JButton("Add Product");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");

        addBtn.addActionListener(e -> openAddDialog());
        updateBtn.addActionListener(e -> openUpdateDialog());
        deleteBtn.addActionListener(e -> deleteProduct());
        refreshBtn.addActionListener(e -> loadData());

        JPanel btnPanel = new JPanel();
        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(refreshBtn);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadData() {
        tableModel.setRowCount(0);
        for (Product p : dao.getAllProducts()) {
            tableModel.addRow(new Object[]{p.getProductId(), p.getName(), p.getDescription(),
                    p.getPrice(), p.getEcoRating(), p.getQuantityOnHand(), p.getReorderLevel()});
        }
    }

    private JPanel createStockInPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JComboBox<Product> productCombo = new JComboBox<>();
        loadCombo(productCombo);
        JTextField qtyField = new JTextField(10);
        JButton stockInBtn = new JButton("Stock In");

        stockInBtn.addActionListener(e -> {
            Product p = (Product) productCombo.getSelectedItem();
            if (p != null) {
                try {
                    int qty = Integer.parseInt(qtyField.getText());
                    if (dao.stockIn(p.getProductId(), qty)) {
                        JOptionPane.showMessageDialog(panel, "Stock Added Successfully!");
                        loadData();
                        loadCombo(productCombo);
                        qtyField.setText("");
                    } else {
                        JOptionPane.showMessageDialog(panel, "Stock In Failed!");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(panel, "Enter valid quantity!");
                }
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Product:"), gbc);
        gbc.gridx = 1; panel.add(productCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1; panel.add(qtyField, gbc);
        gbc.gridx = 1; gbc.gridy = 2; panel.add(stockInBtn, gbc);

        return panel;
    }

    private void loadCombo(JComboBox<Product> combo) {
        combo.removeAllItems();
        for (Product p : dao.getAllProducts()) {
            combo.addItem(p);
        }
    }

    private JPanel createLowStockPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"ID", "Name", "Quantity", "Reorder Level"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable lowTable = new JTable(model);

        List<Product> lowStock = dao.getLowStockProducts();
        for (Product p : lowStock) {
            model.addRow(new Object[]{p.getProductId(), p.getName(), p.getQuantityOnHand(), p.getReorderLevel()});
        }

        if (!lowStock.isEmpty()) {
            JLabel alert = new JLabel("⚠️ " + lowStock.size() + " product(s) need reordering!", JLabel.CENTER);
            alert.setForeground(Color.RED);
            alert.setFont(new Font("Arial", Font.BOLD, 14));
            panel.add(alert, BorderLayout.NORTH);
        }

        panel.add(new JScrollPane(lowTable), BorderLayout.CENTER);
        return panel;
    }

    private void openAddDialog() {
        JDialog d = new JDialog(this, "Add Product", true);
        d.setSize(400, 400);
        d.setLocationRelativeTo(this);
        JPanel p = new JPanel(new GridLayout(7, 2, 10, 10));

        JTextField name = new JTextField();
        JTextField desc = new JTextField();
        JTextField price = new JTextField();
        JComboBox<Integer> rating = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        JTextField qty = new JTextField();
        JTextField reorder = new JTextField();

        p.add(new JLabel("Name:")); p.add(name);
        p.add(new JLabel("Description:")); p.add(desc);
        p.add(new JLabel("Price:")); p.add(price);
        p.add(new JLabel("Eco Rating:")); p.add(rating);
        p.add(new JLabel("Quantity:")); p.add(qty);
        p.add(new JLabel("Reorder Level:")); p.add(reorder);

        JButton save = new JButton("Save");
        save.addActionListener(e -> {
            try {
                Product prod = new Product(
                        name.getText(), desc.getText(), Double.parseDouble(price.getText()),
                        (int) rating.getSelectedItem(), Integer.parseInt(qty.getText()),
                        Integer.parseInt(reorder.getText())
                );
                if (dao.addProduct(prod)) {
                    JOptionPane.showMessageDialog(d, "Product Added!");
                    d.dispose();
                    loadData();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(d, "Please fill all fields!");
            }
        });

        JPanel btnPanel = new JPanel();
        btnPanel.add(save);
        p.add(btnPanel);
        d.add(p);
        d.setVisible(true);
    }

    private void openUpdateDialog() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product!");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        Product prod = dao.getProductById(id);
        if (prod == null) return;

        JDialog d = new JDialog(this, "Update Product", true);
        d.setSize(400, 400);
        JPanel p = new JPanel(new GridLayout(6, 2, 10, 10));

        JTextField name = new JTextField(prod.getName());
        JTextField desc = new JTextField(prod.getDescription());
        JTextField price = new JTextField(String.valueOf(prod.getPrice()));
        JComboBox<Integer> rating = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        rating.setSelectedItem(prod.getEcoRating());
        JTextField reorder = new JTextField(String.valueOf(prod.getReorderLevel()));

        p.add(new JLabel("Name:")); p.add(name);
        p.add(new JLabel("Description:")); p.add(desc);
        p.add(new JLabel("Price:")); p.add(price);
        p.add(new JLabel("Eco Rating:")); p.add(rating);
        p.add(new JLabel("Reorder Level:")); p.add(reorder);

        JButton update = new JButton("Update");
        update.addActionListener(e -> {
            prod.setName(name.getText());
            prod.setDescription(desc.getText());
            prod.setPrice(Double.parseDouble(price.getText()));
            prod.setEcoRating((int) rating.getSelectedItem());
            prod.setReorderLevel(Integer.parseInt(reorder.getText()));
            if (dao.updateProduct(prod)) {
                JOptionPane.showMessageDialog(d, "Updated!");
                d.dispose();
                loadData();
            }
        });

        JPanel btnPanel = new JPanel();
        btnPanel.add(update);
        p.add(btnPanel);
        d.add(p);
        d.setVisible(true);
    }

    private void deleteProduct() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product!");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this product?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (dao.deleteProduct(id)) {
                loadData();
                JOptionPane.showMessageDialog(this, "Deleted!");
            }
        }
    }
}