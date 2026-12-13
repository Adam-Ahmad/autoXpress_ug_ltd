package com.autoxpress.ui;

import com.autoxpress.entity.Product;
import com.autoxpress.service.ReportService;
import com.autoxpress.service.ReportService.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Company-wide executive report panel powered by {@link ReportService}.
 */
public class ReportsPanel extends JPanel {

    private static final SimpleDateFormat TIMESTAMP_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    private final ReportService reportService;

    private JLabel lblSalesValue;
    private JLabel lblProfitValue;
    private JLabel lblClinicValue;
    private JLabel lblInventoryValue;
    private JLabel lblLastUpdated;

    private DefaultTableModel paymentModel;
    private DefaultTableModel topProductsModel;
    private DefaultTableModel clinicStatusModel;
    private DefaultTableModel lowStockModel;

    public ReportsPanel(ReportService reportService) {
        this.reportService = reportService;
        initUI();
        loadReport();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG_WINDOW);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);

        JPanel titleGroup = new JPanel(new GridLayout(2, 1));
        titleGroup.setOpaque(false);
        JLabel lblHeading = new JLabel("Overview Report");
        lblHeading.setFont(UITheme.FONT_SECTION.deriveFont(15f));
        lblHeading.setForeground(UITheme.TEXT_PRIMARY);
        lblLastUpdated = new JLabel("Last updated: -");
        lblLastUpdated.setFont(UITheme.FONT_SUBTITLE);
        lblLastUpdated.setForeground(UITheme.TEXT_MUTED);
        titleGroup.add(lblHeading);
        titleGroup.add(lblLastUpdated);

        JPanel buttonsGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonsGroup.setOpaque(false);
        JButton btnExport = UITheme.createSecondaryButton("Export Report (.txt)");
        JButton btnRefresh = UITheme.createPrimaryButton("Refresh Report");
        btnExport.addActionListener(e -> exportReport());
        btnRefresh.addActionListener(e -> loadReport());
        buttonsGroup.add(btnExport);
        buttonsGroup.add(btnRefresh);

        topBar.add(titleGroup, BorderLayout.WEST);
        topBar.add(buttonsGroup, BorderLayout.EAST);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiGrid.setOpaque(false);

        lblSalesValue = new JLabel("UGX 0.00");
        kpiGrid.add(createKpiCard("TOTAL SALES REVENUE", lblSalesValue));

        lblProfitValue = new JLabel("UGX 0.00");
        kpiGrid.add(createKpiCard("ESTIMATED PRODUCT PROFIT", lblProfitValue));

        lblClinicValue = new JLabel("UGX 0.00");
        kpiGrid.add(createKpiCard("CAR CLINIC REVENUE", lblClinicValue));

        lblInventoryValue = new JLabel("UGX 0.00");
        kpiGrid.add(createKpiCard("INVENTORY STOCK VALUE", lblInventoryValue));

        JPanel northContainer = new JPanel(new BorderLayout(0, 12));
        northContainer.setOpaque(false);
        northContainer.add(topBar, BorderLayout.NORTH);
        northContainer.add(kpiGrid, BorderLayout.CENTER);

        JPanel tablesGrid = new JPanel(new GridLayout(2, 2, 12, 12));
        tablesGrid.setOpaque(false);

        paymentModel = createReadOnlyModel("Payment Type", "Sales", "Billed (UGX)", "Paid (UGX)");
        topProductsModel = createReadOnlyModel("Product", "Units Sold", "Sales (UGX)", "Stock Left");
        clinicStatusModel = createReadOnlyModel("Job Status", "Jobs", "Total Value (UGX)");
        lowStockModel = createReadOnlyModel("Product", "Category", "Stock Left", "Resale (UGX)");

        tablesGrid.add(createTableCard("Sales by Payment Method", paymentModel, 1, 2, 3));
        tablesGrid.add(createTableCard("Top Selling Products", topProductsModel, 1, 2, 3));
        tablesGrid.add(createTableCard("Car Clinic Summary by Status", clinicStatusModel, 1, 2));
        tablesGrid.add(createTableCard("Low Stock Alerts (Stock <= 5)", lowStockModel, 2, 3));

        add(northContainer, BorderLayout.NORTH);
        add(tablesGrid, BorderLayout.CENTER);
    }

    private JPanel createKpiCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createEmptyBorder(3, 0, 0, 0),
                        BorderFactory.createEmptyBorder(10, 12, 10, 12)
                )
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        valueLabel.setForeground(UITheme.TEXT_PRIMARY);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private DefaultTableModel createReadOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel createTableCard(String title, DefaultTableModel model, int... rightAlignCols) {
        JPanel card = UITheme.createCardPanel(title);
        JTable table = new JTable(model);
        UITheme.styleTable(table, rightAlignCols);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1));
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    public void loadReport() {
        try {
            CompanyReportData data = reportService.generateCompanyReport();

            lblSalesValue.setText(UITheme.formatUGX(data.totalSalesRevenue()));


            lblProfitValue.setText(UITheme.formatUGX(data.estimatedProfit()));


            lblClinicValue.setText(UITheme.formatUGX(data.totalClinicRevenue()));


            lblInventoryValue.setText(UITheme.formatUGX(data.inventoryStockValue()));


            paymentModel.setRowCount(0);
            for (PaymentSummary row : data.paymentBreakdown()) {
                paymentModel.addRow(new Object[]{
                        row.paymentType(),
                        row.salesCount(),
                        UITheme.formatAmount(row.billed()),
                        UITheme.formatAmount(row.paid())
                });
            }

            topProductsModel.setRowCount(0);
            for (TopProductSummary row : data.topProducts()) {
                topProductsModel.addRow(new Object[]{
                        row.productName(),
                        row.unitsSold(),
                        UITheme.formatAmount(row.revenue()),
                        row.stockLeft()
                });
            }

            clinicStatusModel.setRowCount(0);
            for (ClinicStatusSummary row : data.clinicBreakdown()) {
                clinicStatusModel.addRow(new Object[]{
                        row.status(),
                        row.jobCount(),
                        UITheme.formatAmount(row.totalCost())
                });
            }

            lowStockModel.setRowCount(0);
            for (Product product : data.lowStockProducts()) {
                lowStockModel.addRow(new Object[]{
                        product.getName(),
                        product.getCategory(),
                        product.getStock(),
                        UITheme.formatAmount(product.getResalePrice())
                });
            }

            lblLastUpdated.setText("Last updated: " + TIMESTAMP_FORMAT.format(new Date()));
        } catch (Exception ex) {
            UITheme.showError(this, "Failed to generate company report: " + ex.getMessage());
        }
    }

    private void exportReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Company Report");
        chooser.setSelectedFile(new File("AutoXpress_Company_Report.txt"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("============================================================\n");
        sb.append("         AUTOXPRESS UGANDA LIMITED - COMPANY REPORT         \n");
        sb.append("============================================================\n");
        sb.append("Generated: ").append(TIMESTAMP_FORMAT.format(new Date())).append("\n\n");

        sb.append("KEY COMPANY SUMMARY\n");
        sb.append("------------------------------------------------------------\n");
        sb.append("Total Sales Revenue     : ").append(lblSalesValue.getText());

        sb.append("Estimated Product Profit: ").append(lblProfitValue.getText());

        sb.append("Car Clinic Revenue      : ").append(lblClinicValue.getText());

        sb.append("Inventory Stock Value   : ").append(lblInventoryValue.getText());


        appendTableSection(sb, "SALES BY PAYMENT METHOD", paymentModel);
        appendTableSection(sb, "TOP SELLING PRODUCTS", topProductsModel);
        appendTableSection(sb, "CAR CLINIC SUMMARY BY STATUS", clinicStatusModel);
        appendTableSection(sb, "LOW STOCK ALERTS (STOCK <= 5)", lowStockModel);

        try {
            Files.writeString(chooser.getSelectedFile().toPath(), sb.toString(), StandardCharsets.UTF_8);
            UITheme.showInfo(this, "Company report exported to:\n" + chooser.getSelectedFile().getAbsolutePath(), "Exported");
        } catch (IOException ex) {
            UITheme.showError(this, "Failed to export report: " + ex.getMessage());
        }
    }

    private void appendTableSection(StringBuilder sb, String title, DefaultTableModel model) {
        sb.append(title).append("\n");
        sb.append("------------------------------------------------------------\n");
        if (model.getRowCount() == 0) {
            sb.append("(No records found)\n\n");
            return;
        }

        for (int c = 0; c < model.getColumnCount(); c++) {
            sb.append(String.format("%-18s", model.getColumnName(c)));
        }
        sb.append("\n");

        for (int r = 0; r < model.getRowCount(); r++) {
            for (int c = 0; c < model.getColumnCount(); c++) {
                sb.append(String.format("%-18s", String.valueOf(model.getValueAt(r, c))));
            }
            sb.append("\n");
        }
        sb.append("\n");
    }
}
