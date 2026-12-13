package com.autoxpress.ui;
import com.autoxpress.service.*;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;

@Component
public class AutoXpressGUI extends JFrame {

    private final ProductService productService;
    private final CustomerService customerService;
    private final SaleService saleService;
    private final ClinicJobService clinicJobService;
    private final ReportService reportService;

    private boolean initialized = false;

    public AutoXpressGUI(
            ProductService productService,
            CustomerService customerService,
            SaleService saleService,
            ClinicJobService clinicJobService,
            ReportService reportService) {

        this.productService = productService;
        this.customerService = customerService;
        this.saleService = saleService;
        this.clinicJobService = clinicJobService;
        this.reportService = reportService;
    }

    public void initAndShow(ConfigurableApplicationContext context) {
        if (!initialized) {
            setTitle("AutoXpress Uganda Limited - Management System");
            setSize(1080, 740);
            setMinimumSize(new Dimension(900, 620));
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLocationRelativeTo(null);

            BufferedImage logoImage = UITheme.loadLogoImage();
            if (logoImage != null) {
                setIconImage(createSquareWindowIcon(logoImage));
            }

            addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    context.close();
                }
            });

            initUI(logoImage);
            initialized = true;
        }
        setVisible(true);
    }

    private void initUI(BufferedImage logoImage) {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG_WINDOW);

        add(createHeaderPanel(logoImage), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_LABEL);
        tabbedPane.setBackground(UITheme.BG_WINDOW);
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(8, 10, 0, 10));

        ProductsPanel productsPanel = new ProductsPanel(productService);
        CustomersPanel customersPanel = new CustomersPanel(customerService);
        SalesPanel salesPanel = new SalesPanel(saleService, productService, customerService, productsPanel);
        ClinicPanel clinicPanel = new ClinicPanel(clinicJobService);
        ReportsPanel reportsPanel = new ReportsPanel(reportService);

        tabbedPane.addTab("  Products  ", productsPanel);
        tabbedPane.addTab("  Customers  ", customersPanel);
        tabbedPane.addTab("  Sales  ", salesPanel);
        tabbedPane.addTab("  Car Clinic  ", clinicPanel);
        tabbedPane.addTab("  Company Report  ", reportsPanel);

        tabbedPane.addChangeListener(e -> {
            java.awt.Component selected = tabbedPane.getSelectedComponent();
            if (selected == productsPanel) {
                productsPanel.loadProducts();
            } else if (selected == customersPanel) {
                customersPanel.loadCustomers();
            } else if (selected == salesPanel) {
                salesPanel.loadSales();
            } else if (selected == clinicPanel) {
                clinicPanel.loadClinicJobs();
            } else if (selected == reportsPanel) {
                reportsPanel.loadReport();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(UITheme.BG_HEADER_ROW);
        footerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)
        ));

        JLabel lblFooterLeft = new JLabel("AutoXpress Uganda Limited  •  All currency values in UGX");
        lblFooterLeft.setFont(UITheme.FONT_SUBTITLE);
        lblFooterLeft.setForeground(UITheme.TEXT_MUTED);

        JLabel lblFooterRight = new JLabel("POWERED BY ADOOMZ");
        lblFooterRight.setFont(UITheme.FONT_SUBTITLE);
        lblFooterRight.setForeground(new Color(22, 128, 61));

        footerPanel.add(lblFooterLeft, BorderLayout.WEST);
        footerPanel.add(lblFooterRight, BorderLayout.EAST);
        add(footerPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel(BufferedImage logoImage) {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(UITheme.BRAND_YELLOW);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, UITheme.BRAND_RED),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)
        ));

        if (logoImage != null) {
            int targetHeight = 52;
            int targetWidth = (int) Math.round((double) logoImage.getWidth() / logoImage.getHeight() * targetHeight);
            ImageIcon scaledLogo = new ImageIcon(UITheme.scaleImage(logoImage, targetWidth, targetHeight));
            header.add(new JLabel(scaledLogo), BorderLayout.WEST);
        }

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel lblTitle = new JLabel("AutoXpress Uganda Limited");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);

        JLabel lblSubtitle = new JLabel("Inventory, Point of Sale & Car Clinic Management");
        lblSubtitle.setFont(UITheme.FONT_SUBTITLE);
        lblSubtitle.setForeground(new Color(55, 65, 81));

        titleBox.add(Box.createVerticalGlue());
        titleBox.add(lblTitle);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(lblSubtitle);
        titleBox.add(Box.createVerticalGlue());

        header.add(titleBox, BorderLayout.CENTER);
        return header;
    }

    private Image createSquareWindowIcon(BufferedImage logoImage) {
        int size = 64;
        BufferedImage icon = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = icon.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(UITheme.BRAND_YELLOW);
        g2.fillRoundRect(0, 0, size, size, 14, 14);

        int drawW = size - 8;
        int drawH = (int) Math.round((double) logoImage.getHeight() / logoImage.getWidth() * drawW);
        int y = (size - drawH) / 2;
        g2.drawImage(logoImage, 4, y, drawW, drawH, null);
        g2.dispose();
        return icon;
    }
}
