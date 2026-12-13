package com.autoxpress.ui;

import com.autoxpress.entity.Customer;
import com.autoxpress.entity.Product;
import com.autoxpress.entity.Sale;
import com.autoxpress.service.CustomerService;
import com.autoxpress.service.ProductService;
import com.autoxpress.service.SaleService;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Point-of-Sale panel powered by {@link SaleService}, {@link ProductService},
 * and {@link CustomerService}.
 */
public class SalesPanel extends JPanel {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final SaleService saleService;
    private final ProductService productService;
    private final CustomerService customerService;
    private final ProductsPanel productsPanel;
    private final Map<Long, BigDecimal> productPrices = new HashMap<>();

    private JComboBox<ComboItem> cmbProduct;
    private JComboBox<ComboItem> cmbCustomer;
    private JComboBox<String> cmbPaymentType;
    private JTextField txtQty;
    private JTextField txtPaid;
    private JCheckBox chkAutoInvoice;

    private JLabel lblTotalPreview;
    private JLabel lblSummary;
    private JTable tblSales;
    private DefaultTableModel model;

    public SalesPanel(SaleService saleService,
                      ProductService productService,
                      CustomerService customerService,
                      ProductsPanel productsPanel) {
        this.saleService = saleService;
        this.productService = productService;
        this.customerService = customerService;
        this.productsPanel = productsPanel;
        initUI();
        loadSales();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG_WINDOW);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel formCard = UITheme.createCardPanel("Record New Sale");
        JPanel fieldsGrid = new JPanel(new GridBagLayout());
        fieldsGrid.setOpaque(false);

        cmbProduct = UITheme.styleComboBox(new JComboBox<>());
        cmbCustomer = UITheme.styleComboBox(new JComboBox<>());
        cmbPaymentType = UITheme.styleComboBox(new JComboBox<>(new String[]{"Cash", "Mobile Money", "Credit"}));
        txtQty = UITheme.styleTextField(new JTextField());
        txtPaid = UITheme.styleTextField(new JTextField());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        addFormField(fieldsGrid, gbc, 0, 0, "Product:", cmbProduct, 1.3);
        addFormField(fieldsGrid, gbc, 2, 0, "Customer:", cmbCustomer, 1.0);
        addFormField(fieldsGrid, gbc, 4, 0, "Quantity:", txtQty, 0.6);

        addFormField(fieldsGrid, gbc, 0, 1, "Payment Type:", cmbPaymentType, 1.3);
        addFormField(fieldsGrid, gbc, 2, 1, "Amount Paid (UGX):", txtPaid, 1.0);

        lblTotalPreview = new JLabel("Estimated Total: --");
        lblTotalPreview.setFont(UITheme.FONT_LABEL);
        lblTotalPreview.setForeground(UITheme.BRAND_RED);
        gbc.gridx = 4;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.6;
        fieldsGrid.add(lblTotalPreview, gbc);
        gbc.gridwidth = 1;

        cmbProduct.addActionListener(e -> updateTotalPreview());
        txtQty.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateTotalPreview(); }
            @Override public void removeUpdate(DocumentEvent e) { updateTotalPreview(); }
            @Override public void changedUpdate(DocumentEvent e) { updateTotalPreview(); }
        });

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionsPanel.setOpaque(false);

        chkAutoInvoice = new JCheckBox("Open invoice after sale", true);
        chkAutoInvoice.setFont(UITheme.FONT_BODY);
        chkAutoInvoice.setForeground(UITheme.TEXT_PRIMARY);
        chkAutoInvoice.setOpaque(false);

        JButton btnClear = UITheme.createSecondaryButton("Clear");
        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");
        JButton btnViewInvoice = UITheme.createSecondaryButton("View Invoice");
        JButton btnRecord = UITheme.createPrimaryButton("Record Sale");

        btnClear.addActionListener(e -> clearFields());
        btnRefresh.addActionListener(e -> loadSales());
        btnViewInvoice.addActionListener(e -> openSelectedInvoice());
        btnRecord.addActionListener(e -> recordSale());

        actionsPanel.add(chkAutoInvoice);
        actionsPanel.add(Box.createHorizontalStrut(8));
        actionsPanel.add(btnClear);
        actionsPanel.add(btnRefresh);
        actionsPanel.add(btnViewInvoice);
        actionsPanel.add(btnRecord);

        formCard.add(fieldsGrid, BorderLayout.CENTER);
        formCard.add(actionsPanel, BorderLayout.SOUTH);

        JPanel tableCard = UITheme.createCardPanel("Sales History (double-click a row to view its invoice)");
        String[] cols = {"ID", "Customer", "Product", "Qty", "Total (UGX)", "Paid (UGX)", "Payment Type", "Sale Date"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblSales = new JTable(model);
        UITheme.styleTable(tblSales, 0, 3, 4, 5);
        tblSales.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblSales.getColumnModel().getColumn(1).setPreferredWidth(150);
        tblSales.getColumnModel().getColumn(2).setPreferredWidth(170);
        tblSales.getColumnModel().getColumn(3).setPreferredWidth(50);

        tblSales.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblSales.getSelectedRow() != -1) {
                    openSelectedInvoice();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblSales);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1));

        lblSummary = new JLabel("Total sales: 0");
        lblSummary.setFont(UITheme.FONT_SUBTITLE);
        lblSummary.setForeground(UITheme.TEXT_MUTED);

        tableCard.add(scrollPane, BorderLayout.CENTER);
        tableCard.add(lblSummary, BorderLayout.SOUTH);

        add(formCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int gridX, int gridY,
                              String label, JComponent field, double weightX) {
        gbc.gridx = gridX;
        gbc.gridy = gridY;
        gbc.weightx = 0.0;
        panel.add(UITheme.createFieldLabel(label), gbc);

        gbc.gridx = gridX + 1;
        gbc.weightx = weightX;
        panel.add(field, gbc);
    }

    private void updateTotalPreview() {
        ComboItem selectedProd = (ComboItem) cmbProduct.getSelectedItem();
        if (selectedProd == null || selectedProd.getId() == 0) {
            lblTotalPreview.setText("Estimated Total: --");
            return;
        }

        BigDecimal unitPrice = productPrices.get(selectedProd.getId());
        if (unitPrice == null) {
            lblTotalPreview.setText("Estimated Total: --");
            return;
        }

        String qtyText = txtQty.getText().trim();
        if (qtyText.isEmpty()) {
            lblTotalPreview.setText("Unit Price: " + UITheme.formatUGX(unitPrice));
            return;
        }

        try {
            int qty = Integer.parseInt(qtyText);
            if (qty > 0) {
                lblTotalPreview.setText("Total: " + UITheme.formatUGX(unitPrice.multiply(BigDecimal.valueOf(qty))));
            } else {
                lblTotalPreview.setText("Unit Price: " + UITheme.formatUGX(unitPrice));
            }
        } catch (NumberFormatException ex) {
            lblTotalPreview.setText("Unit Price: " + UITheme.formatUGX(unitPrice));
        }
    }

    private void recordSale() {
        ComboItem selectedProd = (ComboItem) cmbProduct.getSelectedItem();
        if (selectedProd == null || selectedProd.getId() == 0) {
            UITheme.showWarning(this, "Please select a valid product to sell.");
            return;
        }

        Integer qty = UITheme.parsePositiveInt(this, txtQty, "Quantity");
        if (qty == null) return;

        BigDecimal amtPaid = UITheme.parseNonNegativeBigDecimal(this, txtPaid, "Amount Paid");
        if (amtPaid == null) return;

        ComboItem selectedCust = (ComboItem) cmbCustomer.getSelectedItem();
        Long customerId = (selectedCust != null && selectedCust.getId() > 0) ? selectedCust.getId() : null;
        String paymentType = String.valueOf(cmbPaymentType.getSelectedItem());

        try {
            Sale savedSale = saleService.recordSale(selectedProd.getId(), customerId, qty, paymentType, amtPaid);

            clearFields();
            loadSales();
            if (productsPanel != null) {
                productsPanel.loadProducts();
            }

            if (chkAutoInvoice.isSelected() && savedSale.getId() != null) {
                new InvoiceDialog(SwingUtilities.getWindowAncestor(this), saleService, savedSale.getId());
            } else {
                UITheme.showInfo(
                        this,
                        String.format("Sale recorded successfully.%nTotal: %s%nPaid: %s",
                                UITheme.formatUGX(savedSale.getTotalAmount()),
                                UITheme.formatUGX(savedSale.getAmountPaid())),
                        "Sale Recorded"
                );
            }
        } catch (IllegalStateException | IllegalArgumentException ex) {
            UITheme.showWarning(this, ex.getMessage());
        } catch (Exception ex) {
            UITheme.showError(this, "Transaction failed and was rolled back: " + ex.getMessage());
        }
    }

    public void loadSales() {
        model.setRowCount(0);
        productPrices.clear();
        cmbProduct.removeAllItems();
        cmbCustomer.removeAllItems();

        cmbProduct.addItem(new ComboItem(0, "Select Product"));
        cmbCustomer.addItem(new ComboItem(0, "Guest"));

        try {
            for (Product product : productService.getInStockProducts()) {
                productPrices.put(product.getId(), product.getResalePrice());
                cmbProduct.addItem(new ComboItem(
                        product.getId(),
                        String.format("%s (Stock: %d | %s)",
                                product.getName(), product.getStock(), UITheme.formatUGX(product.getResalePrice()))
                ));
            }

            for (Customer customer : customerService.getAllCustomersAlphabetical()) {
                cmbCustomer.addItem(new ComboItem(customer.getId(), customer.getFullName()));
            }

            BigDecimal totalRevenue = BigDecimal.ZERO;
            for (Sale sale : saleService.getAllSales()) {
                BigDecimal total = sale.getTotalAmount();
                totalRevenue = totalRevenue.add(total);
                String customerName = sale.getCustomer() != null ? sale.getCustomer().getFullName() : "Guest";

                model.addRow(new Object[]{
                        sale.getId(),
                        customerName,
                        sale.getProduct().getName(),
                        sale.getQuantity(),
                        UITheme.formatAmount(total),
                        UITheme.formatAmount(sale.getAmountPaid()),
                        sale.getPaymentType(),
                        sale.getSaleDate() != null ? DATE_FORMAT.format(sale.getSaleDate()) : "-"
                });
            }

            lblSummary.setText(String.format("Total sales: %d  |  Cumulative sales value: %s",
                    model.getRowCount(), UITheme.formatUGX(totalRevenue)));
            updateTotalPreview();
        } catch (Exception ex) {
            UITheme.showError(this, "Failed to load sales data: " + ex.getMessage());
        }
    }

    private void openSelectedInvoice() {
        int row = tblSales.getSelectedRow();
        if (row == -1) {
            UITheme.showWarning(this, "Please select a sale from the table to view its invoice.");
            return;
        }
        long saleId = (long) model.getValueAt(row, 0);
        new InvoiceDialog(SwingUtilities.getWindowAncestor(this), saleService, saleId);
    }

    private void clearFields() {
        if (cmbProduct.getItemCount() > 0) cmbProduct.setSelectedIndex(0);
        if (cmbCustomer.getItemCount() > 0) cmbCustomer.setSelectedIndex(0);
        cmbPaymentType.setSelectedIndex(0);
        txtQty.setText("");
        txtPaid.setText("");
        updateTotalPreview();
    }
}
