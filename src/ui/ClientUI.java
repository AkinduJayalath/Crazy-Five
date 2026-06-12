package ui;

import dao.ClientDAO;
import models.Client;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ClientUI extends JDialog {
    private ClientDAO dao;
    private JTable table;
    private DefaultTableModel model;

    public ClientUI(JFrame parent) {
        super(parent, "Client Management", true);
        dao = new ClientDAO();
        setSize(800, 500);
        setLocationRelativeTo(parent);

        setLayout(new BorderLayout());
        String[] cols = {"ID", "Name", "Email", "Phone", "Address"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        loadData();

        JButton addBtn = new JButton("Add Client");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");

        addBtn.addActionListener(e -> openAddDialog());
        updateBtn.addActionListener(e -> openUpdateDialog());
        deleteBtn.addActionListener(e -> deleteClient());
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
        for (Client c : dao.getAllClients()) {
            model.addRow(new Object[]{c.getClientId(), c.getName(), c.getEmail(), c.getPhone(), c.getAddress()});
        }
    }

    private void openAddDialog() {
        JDialog d = new JDialog(this, "Add Client", true);
        d.setSize(400, 350);
        d.setLocationRelativeTo(this);
        JPanel p = new JPanel(new GridLayout(5, 2, 10, 10));

        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JTextField phone = new JTextField();
        JTextField address = new JTextField();

        p.add(new JLabel("Name:")); p.add(name);
        p.add(new JLabel("Email:")); p.add(email);
        p.add(new JLabel("Phone:")); p.add(phone);
        p.add(new JLabel("Address:")); p.add(address);

        JButton save = new JButton("Save");
        save.addActionListener(e -> {
            if (name.getText().isEmpty()) {
                JOptionPane.showMessageDialog(d, "Name is required!");
                return;
            }
            Client c = new Client(name.getText(), email.getText(), phone.getText(), address.getText());
            if (dao.addClient(c)) {
                JOptionPane.showMessageDialog(d, "Client Added!");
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
            JOptionPane.showMessageDialog(this, "Select a client!");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        Client c = dao.getClientById(id);
        if (c == null) return;

        JDialog d = new JDialog(this, "Update Client", true);
        d.setSize(400, 350);
        JPanel p = new JPanel(new GridLayout(5, 2, 10, 10));

        JTextField name = new JTextField(c.getName());
        JTextField email = new JTextField(c.getEmail());
        JTextField phone = new JTextField(c.getPhone());
        JTextField address = new JTextField(c.getAddress());

        p.add(new JLabel("Name:")); p.add(name);
        p.add(new JLabel("Email:")); p.add(email);
        p.add(new JLabel("Phone:")); p.add(phone);
        p.add(new JLabel("Address:")); p.add(address);

        JButton update = new JButton("Update");
        update.addActionListener(e -> {
            c.setName(name.getText());
            c.setEmail(email.getText());
            c.setPhone(phone.getText());
            c.setAddress(address.getText());
            if (dao.updateClient(c)) {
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

    private void deleteClient() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a client!");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this client?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (dao.deleteClient(id)) {
                loadData();
                JOptionPane.showMessageDialog(this, "Deleted!");
            }
        }
    }
}