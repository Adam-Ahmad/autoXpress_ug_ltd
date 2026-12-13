package com.autoxpress.ui;

import com.autoxpress.entity.Customer;
import com.autoxpress.service.CustomerService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Swing panel for registering and viewing AutoXpress customers via {@link CustomerService}.
 */
public class CustomersPanel extends JPanel {

    private final CustomerService customerService;

    private JTextField txtName;
    private JComboBox<String> cmbType;
    private JTextField txtPhone;

    private DefaultTableModel model;
    private JLabel lblCount;

    public CustomersPanel(CustomerService customerService) {
        this.customerService = customerService;
        initUI();
        loadCustomers();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG_WINDOW);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel formCard = UITheme.createCardPanel("Register Customer");
        JPanel fieldsGrid = new JPanel(new GridBagLayout());
        fieldsGrid.setOpaque(false);

        txtName = UITheme.styleTextField(new JTextField());
        cmbType = UITheme.styleComboBox(new JComboBox<>(new String[]{"Individual", "Organization"}));
        txtPhone = UITheme.styleTextField(new JTextField());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        fieldsGrid.add(UITheme.createFieldLabel("Full Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.4;
        fieldsGrid.add(txtName, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        fieldsGrid.add(UITheme.createFieldLabel("Customer Type:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.8;
        fieldsGrid.add(cmbType, gbc);

        gbc.gridx = 4; gbc.weightx = 0.0;
        fieldsGrid.add(UITheme.createFieldLabel("Phone Number:"), gbc);
        gbc.gridx = 5; gbc.weightx = 1.0;
        fieldsGrid.add(txtPhone, gbc);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionsPanel.setOpaque(false);

        JButton btnClear = UITheme.createSecondaryButton("Clear");
        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");
        JButton btnAdd = UITheme.createPrimaryButton("Add Customer");

        btnClear.addActionListener(e -> clearFields());
        btnRefresh.addActionListener(e -> loadCustomers());
        btnAdd.addActionListener(e -> addCustomer());

        actionsPanel.add(btnClear);
        actionsPanel.add(btnRefresh);
        actionsPanel.add(btnAdd);

        formCard.add(fieldsGrid, BorderLayout.CENTER);
        formCard.add(actionsPanel, BorderLayout.SOUTH);

        JPanel tableCard = UITheme.createCardPanel("Customer Directory");
        String[] cols = {"ID", "Full Name", "Customer Type", "Phone Number"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tblCustomers = new JTable(model);
        UITheme.styleTable(tblCustomers, 0);
        tblCustomers.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblCustomers.getColumnModel().getColumn(1).setPreferredWidth(240);

        JScrollPane scrollPane = new JScrollPane(tblCustomers);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1));

        lblCount = new JLabel("Total customers: 0");
        lblCount.setFont(UITheme.FONT_SUBTITLE);
        lblCount.setForeground(UITheme.TEXT_MUTED);

        tableCard.add(scrollPane, BorderLayout.CENTER);
        tableCard.add(lblCount, BorderLayout.SOUTH);

        add(formCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    private void addCustomer() {
        String fullName = UITheme.requireText(this, txtName, "Full Name");
        if (fullName == null) return;

        String customerType = String.valueOf(cmbType.getSelectedItem());
        String phone = txtPhone.getText().trim();

        try {
            customerService.addCustomer(fullName, customerType, phone);
            UITheme.showInfo(this, "Customer added successfully.", "Success");
            clearFields();
            loadCustomers();
        } catch (Exception ex) {
            UITheme.showError(this, "Failed to add customer: " + ex.getMessage());
        }
    }

    public void loadCustomers() {
        model.setRowCount(0);
        try {
            List<Customer> customers = customerService.getAllCustomersNewestFirst();
            for (Customer customer : customers) {
                String phone = customer.getPhone();
                model.addRow(new Object[]{
                        customer.getId(),
                        customer.getFullName(),
                        customer.getType(),
                        (phone == null || phone.isBlank()) ? "-" : phone
                });
            }
            lblCount.setText("Total customers: " + model.getRowCount());
        } catch (Exception ex) {
            UITheme.showError(this, "Failed to load customers: " + ex.getMessage());
        }
    }

    private void clearFields() {
        txtName.setText("");
        cmbType.setSelectedIndex(0);
        txtPhone.setText("");
        txtName.requestFocusInWindow();
    }
}
