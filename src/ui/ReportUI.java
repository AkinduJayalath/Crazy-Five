package ui;

import dao.ReportDAO;
import javax.swing.*;
import java.awt.*;

public class ReportUI extends JDialog {
    private ReportDAO reportDAO;

    public ReportUI(JFrame parent) {
        super(parent, "Monthly Sales Report", true);
        reportDAO = new ReportDAO();
        setSize(600, 500);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Select Month:"), gbc);
        gbc.gridx = 1;
        JComboBox<Integer> monthCombo = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12});
        String[] monthNames = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        monthCombo.setRenderer((listbox, value, index, isSelected, cellHasFocus) -> {
            return new JLabel(monthNames[value - 1]);
        });
        panel.add(monthCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Select Year:"), gbc);
        gbc.gridx = 1;
        JComboBox<Integer> yearCombo = new JComboBox<>(new Integer[]{2024, 2025, 2026, 2027});
        panel.add(yearCombo, gbc);

        JButton generateBtn = new JButton("Generate Report");
        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(generateBtn, gbc);

        JTextArea reportArea = new JTextArea(15, 40);
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(reportArea);
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(scrollPane, gbc);

        generateBtn.addActionListener(e -> {
            int month = (int) monthCombo.getSelectedItem();
            int year = (int) yearCombo.getSelectedItem();

            double revenue = reportDAO.getMonthlyRevenue(month, year);
            int totalOrders = reportDAO.getTotalOrders(month, year);

            StringBuilder report = new StringBuilder();
            report.append("=".repeat(50)).append("\n");
            report.append("        MONTHLY SALES REPORT\n");
            report.append("=".repeat(50)).append("\n\n");
            report.append("Month: ").append(monthNames[month - 1]).append(" ").append(year).append("\n");
            report.append("Total Orders: ").append(totalOrders).append("\n");
            report.append(String.format("Total Revenue: Rs. %.2f\n", revenue));
            report.append("\n").append("=".repeat(50)).append("\n");
            report.append("        TOP SELLING PRODUCTS\n");
            report.append("=".repeat(50)).append("\n\n");

            var topProducts = reportDAO.getTopProducts(month, year);
            if (topProducts.isEmpty()) {
                report.append("No sales data available for this period.\n");
            } else {
                int rank = 1;
                for (var entry : topProducts.entrySet()) {
                    report.append(rank++).append(". ").append(entry.getKey());
                    report.append(" - ").append(entry.getValue()).append(" units\n");
                }
            }

            reportArea.setText(report.toString());
        });

        add(panel);
    }
}