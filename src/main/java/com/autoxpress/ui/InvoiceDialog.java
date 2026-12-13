package com.autoxpress.ui;

import com.autoxpress.entity.Customer;
import com.autoxpress.entity.Product;
import com.autoxpress.entity.Sale;
import com.autoxpress.service.SaleService;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.format.DateTimeFormatter;

/**
 * Modal dialog that renders, prints, and exports a formatted sales invoice
 * loaded via {@link SaleService}.
 */
public class InvoiceDialog extends JDialog implements Printable {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final SaleService saleService;
    private final long saleId;

    private JPanel invoiceSheet;

    private String invoiceNumber;
    private String saleDateText;
    private String customerName;
    private String customerType;
    private String customerPhone;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private String paymentType;

    public InvoiceDialog(Window owner, SaleService saleService, long saleId) {
        super(owner, "Sales Invoice", ModalityType.APPLICATION_MODAL);
        this.saleService = saleService;
        this.saleId = saleId;

        if (!loadInvoiceData()) {
            dispose();
            return;
        }

        initUI();
        setSize(580, 620);
        setResizable(false);
        setLocationRelativeTo(owner);
        setVisible(true);
    }

    private boolean loadInvoiceData() {
        try {
            Sale sale = saleService.getSaleForInvoice(saleId);
            Customer customer = sale.getCustomer();
            Product product = sale.getProduct();

            invoiceNumber = String.format("INV-%05d", sale.getId());
            saleDateText = sale.getSaleDate() != null ? DATE_FORMAT.format(sale.getSaleDate()) : "-";
            customerName = customer != null ? customer.getFullName() : "Walk-in / Guest";
            customerType = customer != null ? customer.getType() : "Guest";
            customerPhone = (customer != null && customer.getPhone() != null && !customer.getPhone().isBlank())
                    ? customer.getPhone() : "-";
            productName = product.getName();
            quantity = sale.getQuantity();
            unitPrice = product.getResalePrice();
            totalAmount = sale.getTotalAmount();
            amountPaid = sale.getAmountPaid();
            paymentType = sale.getPaymentType();
            return true;
        } catch (Exception ex) {
            UITheme.showError(getOwner(), "Failed to load invoice details: " + ex.getMessage());
            return false;
        }
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 10));
        getContentPane().setBackground(UITheme.BG_WINDOW);

        invoiceSheet = new JPanel();
        invoiceSheet.setLayout(new BoxLayout(invoiceSheet, BoxLayout.Y_AXIS));
        invoiceSheet.setBackground(Color.WHITE);
        invoiceSheet.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(20, 24, 20, 24)
        ));

        // 1. Company Header Banner
        JPanel headerPanel = new JPanel(new BorderLayout(12, 0));
        headerPanel.setBackground(UITheme.BRAND_YELLOW);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, UITheme.BRAND_RED),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

        BufferedImage logo = UITheme.loadLogoImage();
        if (logo != null) {
            int h = 40;
            int w = (int) Math.round((double) logo.getWidth() / logo.getHeight() * h);
            headerPanel.add(new JLabel(new ImageIcon(UITheme.scaleImage(logo, w, h))), BorderLayout.WEST);
        }

        JPanel companyInfo = new JPanel(new GridLayout(2, 1));
        companyInfo.setOpaque(false);
        JLabel lblCompany = new JLabel("AutoXpress Uganda Limited", SwingConstants.RIGHT);
        lblCompany.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblCompany.setForeground(UITheme.TEXT_PRIMARY);
        JLabel lblDocType = new JLabel("OFFICIAL SALES INVOICE", SwingConstants.RIGHT);
        lblDocType.setFont(UITheme.FONT_LABEL);
        lblDocType.setForeground(UITheme.BRAND_RED);
        companyInfo.add(lblCompany);
        companyInfo.add(lblDocType);
        headerPanel.add(companyInfo, BorderLayout.CENTER);

        // 2. Metadata & Customer Section
        JPanel metaPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        metaPanel.setOpaque(false);
        metaPanel.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));
        metaPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        metaPanel.add(createInfoBox("BILLED TO", customerName, "Type: " + customerType, "Phone: " + customerPhone));
        metaPanel.add(createInfoBox("INVOICE DETAILS", "Invoice No: " + invoiceNumber,
                "Date: " + saleDateText, "Payment: " + paymentType));

        // 3. Itemized Product Line
        JPanel itemsHeader = new JPanel(new GridLayout(1, 4, 8, 0));
        itemsHeader.setBackground(UITheme.BG_HEADER_ROW);
        itemsHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 0, UITheme.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        itemsHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        itemsHeader.add(makeHeaderCell("Item / Product", SwingConstants.LEFT));
        itemsHeader.add(makeHeaderCell("Qty", SwingConstants.RIGHT));
        itemsHeader.add(makeHeaderCell("Unit Price", SwingConstants.RIGHT));
        itemsHeader.add(makeHeaderCell("Line Total", SwingConstants.RIGHT));

        JPanel itemRow = new JPanel(new GridLayout(1, 4, 8, 0));
        itemRow.setOpaque(false);
        itemRow.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(10, 8, 10, 8)
        ));
        itemRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        itemRow.add(makeBodyCell(productName, SwingConstants.LEFT));
        itemRow.add(makeBodyCell(String.valueOf(quantity), SwingConstants.RIGHT));
        itemRow.add(makeBodyCell(UITheme.formatAmount(unitPrice), SwingConstants.RIGHT));
        itemRow.add(makeBodyCell(UITheme.formatAmount(totalAmount), SwingConstants.RIGHT));

        // 4. Totals & Balance
        BigDecimal difference = totalAmount.subtract(amountPaid);
        String balanceLabel = difference.compareTo(BigDecimal.ZERO) >= 0 ? "Balance Due:" : "Change Given:";
        BigDecimal balanceValue = difference.abs();

        JPanel totalsWrapper = new JPanel(new BorderLayout());
        totalsWrapper.setOpaque(false);
        totalsWrapper.setBorder(BorderFactory.createEmptyBorder(16, 0, 10, 0));
        totalsWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JPanel totalsGrid = new JPanel(new GridLayout(3, 2, 16, 6));
        totalsGrid.setOpaque(false);
        totalsGrid.add(makeTotalLabel("Total Amount:", false));
        totalsGrid.add(makeTotalValue(UITheme.formatUGX(totalAmount), true));
        totalsGrid.add(makeTotalLabel("Amount Paid:", false));
        totalsGrid.add(makeTotalValue(UITheme.formatUGX(amountPaid), false));
        totalsGrid.add(makeTotalLabel(balanceLabel, true));
        totalsGrid.add(makeTotalValue(UITheme.formatUGX(balanceValue), true));
        totalsWrapper.add(totalsGrid, BorderLayout.EAST);

        // 5. Thank-you Note
        JLabel lblThanks = new JLabel("Thank you for doing business with AutoXpress Uganda Limited.", SwingConstants.CENTER);
        lblThanks.setFont(UITheme.FONT_SUBTITLE);
        lblThanks.setForeground(UITheme.TEXT_MUTED);
        lblThanks.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblThanks.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        invoiceSheet.add(headerPanel);
        invoiceSheet.add(metaPanel);
        invoiceSheet.add(itemsHeader);
        invoiceSheet.add(itemRow);
        invoiceSheet.add(totalsWrapper);
        invoiceSheet.add(Box.createVerticalGlue());
        invoiceSheet.add(lblThanks);

        JPanel sheetMargin = new JPanel(new BorderLayout());
        sheetMargin.setBackground(UITheme.BG_WINDOW);
        sheetMargin.setBorder(BorderFactory.createEmptyBorder(14, 16, 4, 16));
        sheetMargin.add(invoiceSheet, BorderLayout.CENTER);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        actionsPanel.setBackground(UITheme.BG_WINDOW);
        actionsPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 6, 12));

        JButton btnSaveTxt = UITheme.createSecondaryButton("Save Receipt (.txt)");
        JButton btnPrint = UITheme.createPrimaryButton("Print Invoice");
        JButton btnClose = UITheme.createSecondaryButton("Close");

        btnSaveTxt.addActionListener(e -> saveAsText());
        btnPrint.addActionListener(e -> printInvoice());
        btnClose.addActionListener(e -> dispose());

        actionsPanel.add(btnSaveTxt);
        actionsPanel.add(btnPrint);
        actionsPanel.add(btnClose);

        add(sheetMargin, BorderLayout.CENTER);
        add(actionsPanel, BorderLayout.SOUTH);
    }

    private JPanel createInfoBox(String heading, String line1, String line2, String line3) {
        JPanel box = new JPanel(new GridLayout(4, 1, 0, 2));
        box.setOpaque(false);
        JLabel lblHeading = new JLabel(heading);
        lblHeading.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblHeading.setForeground(UITheme.TEXT_MUTED);
        box.add(lblHeading);
        box.add(makeBodyCell(line1, SwingConstants.LEFT));
        box.add(makeBodyCell(line2, SwingConstants.LEFT));
        box.add(makeBodyCell(line3, SwingConstants.LEFT));
        return box;
    }

    private JLabel makeHeaderCell(String text, int align) {
        JLabel label = new JLabel(text, align);
        label.setFont(UITheme.FONT_LABEL);
        label.setForeground(UITheme.TEXT_PRIMARY);
        return label;
    }

    private JLabel makeBodyCell(String text, int align) {
        JLabel label = new JLabel(text, align);
        label.setFont(UITheme.FONT_BODY);
        label.setForeground(UITheme.TEXT_PRIMARY);
        return label;
    }

    private JLabel makeTotalLabel(String text, boolean highlight) {
        JLabel label = new JLabel(text, SwingConstants.RIGHT);
        label.setFont(highlight ? UITheme.FONT_SECTION : UITheme.FONT_BODY);
        label.setForeground(highlight ? UITheme.BRAND_RED : UITheme.TEXT_MUTED);
        return label;
    }

    private JLabel makeTotalValue(String text, boolean bold) {
        JLabel label = new JLabel(text, SwingConstants.RIGHT);
        label.setFont(bold ? UITheme.FONT_SECTION : UITheme.FONT_BODY);
        label.setForeground(UITheme.TEXT_PRIMARY);
        return label;
    }

    private void printInvoice() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("AutoXpress Invoice " + invoiceNumber);
        job.setPrintable(this);

        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                UITheme.showError(this, "Printing failed: " + ex.getMessage());
            }
        }
    }

    private void saveAsText() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Sales Receipt");
        chooser.setSelectedFile(new File(invoiceNumber + ".txt"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        BigDecimal difference = totalAmount.subtract(amountPaid);
        String balanceLine = difference.compareTo(BigDecimal.ZERO) >= 0
                ? String.format("Balance Due  : %s", UITheme.formatUGX(difference))
                : String.format("Change Given : %s", UITheme.formatUGX(difference.abs()));

        String content = String.join(System.lineSeparator(),
                "====================================================",
                "            AUTOXPRESS UGANDA LIMITED               ",
                "               OFFICIAL SALES INVOICE               ",
                "====================================================",
                "Invoice No   : " + invoiceNumber,
                "Sale Date    : " + saleDateText,
                "Customer     : " + customerName + " (" + customerType + ")",
                "Phone        : " + customerPhone,
                "Payment Type : " + paymentType,
                "----------------------------------------------------",
                "Product      : " + productName,
                "Quantity     : " + quantity,
                "Unit Price   : " + UITheme.formatUGX(unitPrice),
                "----------------------------------------------------",
                "Total Amount : " + UITheme.formatUGX(totalAmount),
                "Amount Paid  : " + UITheme.formatUGX(amountPaid),
                balanceLine,
                "====================================================",
                "Thank you for choosing AutoXpress Uganda Limited!"
        );

        try {
            Files.writeString(chooser.getSelectedFile().toPath(), content, StandardCharsets.UTF_8);
            UITheme.showInfo(this, "Receipt saved to:\n" + chooser.getSelectedFile().getAbsolutePath(), "Saved");
        } catch (IOException ex) {
            UITheme.showError(this, "Failed to save receipt: " + ex.getMessage());
        }
    }

    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) {
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }

        Graphics2D g2 = (Graphics2D) graphics;
        g2.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

        double scaleX = pageFormat.getImageableWidth() / invoiceSheet.getWidth();
        double scaleY = pageFormat.getImageableHeight() / invoiceSheet.getHeight();
        double scale = Math.min(1.0, Math.min(scaleX, scaleY));
        g2.scale(scale, scale);

        invoiceSheet.printAll(g2);
        return PAGE_EXISTS;
    }
}
