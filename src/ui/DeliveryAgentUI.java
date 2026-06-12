package ui;

import dao.DeliveryAgentDAO;
import models.DeliveryAgent;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DeliveryAgentUI extends JDialog {
    private DeliveryAgentDAO dao;
    private JTable table;
    private DefaultTableModel model;

    public DeliveryAgentUI(JFrame parent) {
        super(parent, "Delivery Agent Management", true);
        dao = new DeliveryAgentDAO();
        setSize(800, 500);
        setLocationRelativeTo(parent);

        setLayout(new BorderLayout());
        String[] cols = {"ID", "Name", "Phone", "Vehicle No", "Email", "Available"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        loadData();

        JButton addBtn = new JButton("Add Agent");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");

        addBtn.addActionListener(e -> openAddDialog());
        updateBtn.addActionListener(e -> openUpdateDialog());
        deleteBtn.addActionListener(e -> deleteAgent());
        refreshBtn.addActionListener(e -> loadData());

        JPanel btnPanel = new JPanel();
        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(refreshBtn);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void loadData() {
        model.setRowCount(0);
        for (DeliveryAgent a : dao.getAllAgents()) {
            model.addRow(new Object[]{a.getAgentId(), a.getName(), a.getPhone(),
                    a.getVehicleNo(), a.getEmail(), a.isAvailable() ? "Yes" : "No"});
        }
    }

    private void openAddDialog() {
        JDialog d = new JDialog(this, "Add Agent", true);
        d.setSize(400, 350);
        d.setLocationRelativeTo(this);
        JPanel p = new JPanel(new GridLayout(5, 2, 10, 10));

        JTextField name = new JTextField();
        JTextField phone = new JTextField();
        JTextField vehicle = new JTextField();
        JTextField email = new JTextField();

        p.add(new JLabel("Name:")); p.add(name);
        p.add(new JLabel("Phone:")); p.add(phone);
        p.add(new JLabel("Vehicle No:")); p.add(vehicle);
        p.add(new JLabel("Email:")); p.add(email);

        JButton save = new JButton("Save");
        save.addActionListener(e -> {
            if (name.getText().isEmpty() || vehicle.getText().isEmpty()) {
                JOptionPane.showMessageDialog(d, "Name and Vehicle No are required!");
                return;
            }
            DeliveryAgent a = new DeliveryAgent(name.getText(), phone.getText(), vehicle.getText(), email.getText());
            if (dao.addAgent(a)) {
                JOptionPane.showMessageDialog(d, "Agent Added!");
                d.dispose();
                loadData();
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
            JOptionPane.showMessageDialog(this, "Select an agent!");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        DeliveryAgent a = dao.getAgentById(id);
        if (a == null) return;

        JDialog d = new JDialog(this, "Update Agent", true);
        d.setSize(400, 350);
        JPanel p = new JPanel(new GridLayout(5, 2, 10, 10));

        JTextField name = new JTextField(a.getName());
        JTextField phone = new JTextField(a.getPhone());
        JTextField vehicle = new JTextField(a.getVehicleNo());
        JTextField email = new JTextField(a.getEmail());

        p.add(new JLabel("Name:")); p.add(name);
        p.add(new JLabel("Phone:")); p.add(phone);
        p.add(new JLabel("Vehicle No:")); p.add(vehicle);
        p.add(new JLabel("Email:")); p.add(email);

        JButton update = new JButton("Update");
        update.addActionListener(e -> {
            a.setName(name.getText());
            a.setPhone(phone.getText());
            a.setVehicleNo(vehicle.getText());
            a.setEmail(email.getText());
            if (dao.updateAgent(a)) {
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

    private void deleteAgent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an agent!");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this agent?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (dao.deleteAgent(id)) {
                loadData();
                JOptionPane.showMessageDialog(this, "Deleted!");
            }
        }
    }
}