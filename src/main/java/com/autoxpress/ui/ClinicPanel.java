package com.autoxpress.ui;

import com.autoxpress.entity.ClinicJob;
import com.autoxpress.service.ClinicJobService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Swing panel for managing Car Clinic service jobs via {@link ClinicJobService}.
 */
public class ClinicPanel extends JPanel {

    private static final String[] STATUS_OPTIONS = {"Pending", "In Progress", "Completed", "Cancelled"};
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ClinicJobService clinicJobService;

    private JTextField txtVehicle;
    private JTextField txtService;
    private JTextField txtCost;

    private JTable tblClinic;
    private DefaultTableModel model;
    private JLabel lblSummary;

    public ClinicPanel(ClinicJobService clinicJobService) {
        this.clinicJobService = clinicJobService;
        initUI();
        loadClinicJobs();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG_WINDOW);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel formCard = UITheme.createCardPanel("Register Car Clinic Job");
        JPanel fieldsGrid = new JPanel(new GridBagLayout());
        fieldsGrid.setOpaque(false);

        txtVehicle = UITheme.styleTextField(new JTextField());
        txtService = UITheme.styleTextField(new JTextField());
        txtCost = UITheme.styleTextField(new JTextField());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        fieldsGrid.add(UITheme.createFieldLabel("Vehicle Reg No:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.9;
        fieldsGrid.add(txtVehicle, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        fieldsGrid.add(UITheme.createFieldLabel("Service Type:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.3;
        fieldsGrid.add(txtService, gbc);

        gbc.gridx = 4; gbc.weightx = 0.0;
        fieldsGrid.add(UITheme.createFieldLabel("Estimated Cost (UGX):"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.9;
        fieldsGrid.add(txtCost, gbc);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionsPanel.setOpaque(false);

        JButton btnClear = UITheme.createSecondaryButton("Clear");
        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");
        JButton btnUpdate = UITheme.createSecondaryButton("Update Status");
        JButton btnAdd = UITheme.createPrimaryButton("Register Job");

        btnClear.addActionListener(e -> clearFields());
        btnRefresh.addActionListener(e -> loadClinicJobs());
        btnUpdate.addActionListener(e -> updateStatus());
        btnAdd.addActionListener(e -> addJob());

        actionsPanel.add(btnClear);
        actionsPanel.add(btnRefresh);
        actionsPanel.add(btnUpdate);
        actionsPanel.add(btnAdd);

        formCard.add(fieldsGrid, BorderLayout.CENTER);
        formCard.add(actionsPanel, BorderLayout.SOUTH);

        JPanel tableCard = UITheme.createCardPanel("Service Jobs Queue");
        String[] cols = {"ID", "Vehicle No", "Service Type", "Cost (UGX)", "Status", "Registered Date"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblClinic = new JTable(model);
        UITheme.styleTable(tblClinic, 0, 3);
        tblClinic.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblClinic.getColumnModel().getColumn(2).setPreferredWidth(200);

        JScrollPane scrollPane = new JScrollPane(tblClinic);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1));

        lblSummary = new JLabel("Total jobs: 0");
        lblSummary.setFont(UITheme.FONT_SUBTITLE);
        lblSummary.setForeground(UITheme.TEXT_MUTED);

        tableCard.add(scrollPane, BorderLayout.CENTER);
        tableCard.add(lblSummary, BorderLayout.SOUTH);

        add(formCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    private void addJob() {
        String vehicleNo = UITheme.requireText(this, txtVehicle, "Vehicle Reg No");
        if (vehicleNo == null) return;

        String serviceType = UITheme.requireText(this, txtService, "Service Type");
        if (serviceType == null) return;

        BigDecimal cost = UITheme.parseNonNegativeBigDecimal(this, txtCost, "Estimated Cost");
        if (cost == null) return;

        try {
            clinicJobService.registerJob(vehicleNo, serviceType, cost);
            UITheme.showInfo(this, "Clinic job registered successfully.", "Success");
            clearFields();
            loadClinicJobs();
        } catch (Exception ex) {
            UITheme.showError(this, "Failed to register clinic job: " + ex.getMessage());
        }
    }

    private void updateStatus() {
        int row = tblClinic.getSelectedRow();
        if (row == -1) {
            UITheme.showWarning(this, "Please select a job from the table to update its status.");
            return;
        }

        long jobId = (long) model.getValueAt(row, 0);
        String vehicleNo = String.valueOf(model.getValueAt(row, 1));
        String currentStatus = String.valueOf(model.getValueAt(row, 4));

        String newStatus = (String) JOptionPane.showInputDialog(
                this,
                "Select new status for vehicle " + vehicleNo + ":",
                "Update Job Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                STATUS_OPTIONS,
                currentStatus
        );

        if (newStatus != null && !newStatus.isBlank()) {
            try {
                clinicJobService.updateStatus(jobId, newStatus);
                loadClinicJobs();
            } catch (Exception ex) {
                UITheme.showError(this, "Failed to update job status: " + ex.getMessage());
            }
        }
    }

    public void loadClinicJobs() {
        model.setRowCount(0);
        try {
            List<ClinicJob> jobs = clinicJobService.getAllJobs();
            int activeCount = 0;
            for (ClinicJob job : jobs) {
                String status = job.getStatus() != null ? job.getStatus() : "Pending";
                if ("Pending".equalsIgnoreCase(status) || "In Progress".equalsIgnoreCase(status)) {
                    activeCount++;
                }
                model.addRow(new Object[]{
                        job.getId(),
                        job.getVehicleNo(),
                        job.getServiceType(),
                        UITheme.formatAmount(job.getCost()),
                        status,
                        job.getJobDate() != null ? DATE_FORMAT.format(job.getJobDate()) : "-"
                });
            }
            lblSummary.setText(String.format("Total jobs: %d  |  Active (Pending / In Progress): %d",
                    model.getRowCount(), activeCount));
        } catch (Exception ex) {
            UITheme.showError(this, "Failed to load clinic jobs: " + ex.getMessage());
        }
    }

    private void clearFields() {
        txtVehicle.setText("");
        txtService.setText("");
        txtCost.setText("");
        txtVehicle.requestFocusInWindow();
    }
}
