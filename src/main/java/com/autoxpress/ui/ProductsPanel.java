package com.autoxpress.ui;

import com.autoxpress.entity.Product;
import com.autoxpress.service.ProductService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Swing panel for managing AutoXpress products via {@link ProductService}.
 *
 * <p>Provides dropdown selectors for product category ({@code New} / {@code Used}) and
 * type ({@code Tire} / {@code Spare Part}), stock adjustments, and a live inventory table.</p>
 */
public class ProductsPanel extends JPanel {

    private final ProductService productService;

    private JTextField txtName;
    private JComboBox<String> cmbCategory;
    private JComboBox<String> cmbType;
    private JTextField txtOrigin;
    private JTextField txtCost;
    private JTextField txtResale;
    private JTextField txtStock;

    private JTable tblProducts;
    private DefaultTableModel model;
    private JLabel lblCount;

    public ProductsPanel(ProductService productService) {
        this.productService = productService;
        initUI();
        loadProducts();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG_WINDOW);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        // --- Top Card: Add Product Form ---
        JPanel formCard = UITheme.createCardPanel("Add New Product");
        JPanel fieldsGrid = new JPanel(new GridBagLayout());
        fieldsGrid.setOpaque(false);

        txtName = UITheme.styleTextField(new JTextField());
        cmbCategory = UITheme.styleComboBox(new JComboBox<>(new String[]{"New", "Used"}));
        cmbType = UITheme.styleComboBox(new JComboBox<>(new String[]{"Tire", "Spare Part"}));
        txtOrigin = UITheme.styleTextField(new JTextField());
        txtCost = UITheme.styleTextField(new JTextField());
        txtResale = UITheme.styleTextField(new JTextField());
        txtStock = UITheme.styleTextField(new JTextField());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Row 0: Name, Category, Type, Origin
        addFormField(fieldsGrid, gbc, 0, 0, "Product Name:", txtName);
        addFormField(fieldsGrid, gbc, 2, 0, "Condition:", cmbCategory);
        addFormField(fieldsGrid, gbc, 4, 0, "Category:", cmbType);
        addFormField(fieldsGrid, gbc, 6, 0, "Origin:", txtOrigin);

        // Row 1: Cost Price, Resale Price, Initial Stock
        addFormField(fieldsGrid, gbc, 0, 1, "Cost Price (UGX):", txtCost);
        addFormField(fieldsGrid, gbc, 2, 1, "Resale Price (UGX):", txtResale);
        addFormField(fieldsGrid, gbc, 4, 1, "Initial Stock:", txtStock);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionsPanel.setOpaque(false);

        JButton btnClear = UITheme.createSecondaryButton("Clear");
        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");
        JButton btnRestock = UITheme.createSecondaryButton("Update Stock");
        JButton btnAdd = UITheme.createPrimaryButton("Add Product");

        btnClear.addActionListener(e -> clearFields());
        btnRefresh.addActionListener(e -> loadProducts());
        btnRestock.addActionListener(e -> updateSelectedStock());
        btnAdd.addActionListener(e -> addProduct());

        actionsPanel.add(btnClear);
        actionsPanel.add(btnRefresh);
        actionsPanel.add(btnRestock);
        actionsPanel.add(btnAdd);

        formCard.add(fieldsGrid, BorderLayout.CENTER);
        formCard.add(actionsPanel, BorderLayout.SOUTH);

        // --- Center Card: Inventory Table ---
        JPanel tableCard = UITheme.createCardPanel("Product Inventory");
        String[] cols = {"ID", "Product Name", "Category", "Condition", "Origin", "Cost (UGX)", "Resale (UGX)", "Stock"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblProducts = new JTable(model);
        UITheme.styleTable(tblProducts, 0, 5, 6, 7);
        tblProducts.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblProducts.getColumnModel().getColumn(1).setPreferredWidth(200);
        tblProducts.getColumnModel().getColumn(7).setPreferredWidth(70);

        JScrollPane scrollPane = new JScrollPane(tblProducts);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1));

        lblCount = new JLabel("Total products: 0");
        lblCount.setFont(UITheme.FONT_SUBTITLE);
        lblCount.setForeground(UITheme.TEXT_MUTED);

        tableCard.add(scrollPane, BorderLayout.CENTER);
        tableCard.add(lblCount, BorderLayout.SOUTH);

        add(formCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int gridX, int gridY, String label, JComponent field) {
        gbc.gridx = gridX;
        gbc.gridy = gridY;
        gbc.weightx = 0.0;
        panel.add(UITheme.createFieldLabel(label), gbc);

        gbc.gridx = gridX + 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    /** Validates inputs and persists a new product through {@link ProductService}. */
    private void addProduct() {
        String name = UITheme.requireText(this, txtName, "Product Name");
        if (name == null) return;

        String category = String.valueOf(cmbCategory.getSelectedItem());
        String type = String.valueOf(cmbType.getSelectedItem());

        String origin = UITheme.requireText(this, txtOrigin, "Origin");
        if (origin == null) return;

        BigDecimal costPrice = UITheme.parseNonNegativeBigDecimal(this, txtCost, "Cost Price");
        if (costPrice == null) return;

        BigDecimal resalePrice = UITheme.parseNonNegativeBigDecimal(this, txtResale, "Resale Price");
        if (resalePrice == null) return;

        Integer stock = UITheme.parseNonNegativeInt(this, txtStock, "Initial Stock");
        if (stock == null) return;

        try {
            productService.addProduct(name, category, type, origin, costPrice, resalePrice, stock);
            UITheme.showInfo(this, "Product added successfully.", "Success");
            clearFields();
            loadProducts();
        } catch (Exception ex) {
            UITheme.showError(this, "Failed to add product: " + ex.getMessage());
        }
    }

    /** Prompts for a new stock quantity on the selected row and persists via Hibernate. */
    private void updateSelectedStock() {
        int selectedRow = tblProducts.getSelectedRow();
        if (selectedRow == -1) {
            UITheme.showWarning(this, "Please select a product from the table to update its stock.");
            return;
        }

        long productId = (long) model.getValueAt(selectedRow, 0);
        String productName = String.valueOf(model.getValueAt(selectedRow, 1));
        String currentStock = String.valueOf(model.getValueAt(selectedRow, 7));

        String input = (String) JOptionPane.showInputDialog(
                this,
                "Enter updated stock quantity for \"" + productName + "\":",
                "Update Stock",
                JOptionPane.PLAIN_MESSAGE,
                null,
                null,
                currentStock
        );

        if (input == null) {
            return;
        }

        try {
            int newStock = Integer.parseInt(input.trim());
            productService.updateStock(productId, newStock);
            loadProducts();
        } catch (NumberFormatException ex) {
            UITheme.showWarning(this, "Please enter a valid whole number for stock.");
        } catch (Exception ex) {
            UITheme.showError(this, "Failed to update stock: " + ex.getMessage());
        }
    }

    /** Reloads all products from Hibernate/JPA into the inventory table. */
    public void loadProducts() {
        model.setRowCount(0);
        try {
            List<Product> products = productService.getAllProducts();
            int lowStockCount = 0;
            for (Product product : products) {
                int stock = product.getStock() != null ? product.getStock() : 0;
                if (stock <= 5) {
                    lowStockCount++;
                }
                model.addRow(new Object[]{
                        product.getId(),
                        product.getName(),
                        product.getCategory(),
                        product.getType(),
                        product.getOrigin(),
                        UITheme.formatAmount(product.getCostPrice()),
                        UITheme.formatAmount(product.getResalePrice()),
                        stock
                });
            }
            lblCount.setText(String.format("Total products: %d  |  Low stock (<= 5): %d",
                    model.getRowCount(), lowStockCount));
        } catch (Exception ex) {
            UITheme.showError(this, "Failed to load products: " + ex.getMessage());
        }
    }

    private void clearFields() {
        txtName.setText("");
        cmbCategory.setSelectedIndex(0);
        cmbType.setSelectedIndex(0);
        txtOrigin.setText("");
        txtCost.setText("");
        txtResale.setText("");
        txtStock.setText("");
        txtName.requestFocusInWindow();
    }
}
