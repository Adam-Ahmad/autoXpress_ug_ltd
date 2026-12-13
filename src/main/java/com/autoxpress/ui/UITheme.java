package com.autoxpress.ui;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;

/**
 * Shared visual theme, branding utilities, table styling, and input validation helpers
 * for the AutoXpress Uganda Limited desktop application.
 */
public final class UITheme {

    // -------------------------------------------------------------------------
    // Brand & UI Color Palette (aligned with AutoXpress Logo.png)
    // -------------------------------------------------------------------------
    public static final Color BRAND_YELLOW = new Color(251, 224, 0);
    public static final Color BRAND_RED = new Color(216, 25, 33);
    public static final Color BRAND_RED_HOVER = new Color(185, 20, 28);

    public static final Color TEXT_PRIMARY = new Color(31, 41, 55);
    public static final Color TEXT_MUTED = new Color(107, 114, 128);

    public static final Color BG_WINDOW = new Color(244, 246, 249);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_HEADER_ROW = new Color(248, 250, 252);
    public static final Color ROW_ALT = new Color(249, 251, 253);
    public static final Color SELECTION_BG = new Color(254, 243, 199);

    public static final Color BORDER_LIGHT = new Color(218, 223, 230);
    public static final Color BTN_SECONDARY_BG = new Color(238, 241, 245);
    public static final Color BTN_SECONDARY_HOVER = new Color(224, 229, 236);

    // -------------------------------------------------------------------------
    // Typography
    // -------------------------------------------------------------------------
    private static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 19);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_LABEL = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BUTTON = new Font(FONT_FAMILY, Font.BOLD, 12);

    private static final DecimalFormat MONEY_FORMAT = new DecimalFormat("#,##0.00");

    private UITheme() {
    }

    /**
     * Scales all default Swing UI fonts to a consistent point size before building frames.
     *
     * @param newSize target point size
     */
    public static void setGlobalFontSize(float newSize) {
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource orig) {
                UIManager.put(key, new FontUIResource(orig.deriveFont(newSize)));
            }
        }
    }

    // -------------------------------------------------------------------------
    // Logo & Image Loading
    // -------------------------------------------------------------------------

    /**
     * Loads {@code Logo.png} from the classpath or local project directories.
     */
    public static BufferedImage loadLogoImage() {
        try (InputStream in = UITheme.class.getResourceAsStream("/Logo.png")) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (Exception ignored) {
            // Fall through to filesystem locations
        }

        String[] fallbackPaths = {
                "src/main/resources/Logo.png",
                "Logo.png",
                "../Logo.png",
                "AutoXpressUgandaLtd/src/main/resources/Logo.png"
        };
        for (String path : fallbackPaths) {
            File file = new File(path);
            if (file.isFile()) {
                try {
                    return ImageIO.read(file);
                } catch (Exception ignored) {
                    // Try next candidate
                }
            }
        }
        return null;
    }

    /**
     * Scales an image using bicubic interpolation for crisp logo rendering.
     */
    public static BufferedImage scaleImage(Image source, int targetWidth, int targetHeight) {
        BufferedImage scaled = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = scaled.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(source, 0, 0, targetWidth, targetHeight, null);
        g2.dispose();
        return scaled;
    }

    // -------------------------------------------------------------------------
    // Component & Container Styling
    // -------------------------------------------------------------------------

    public static JPanel createCardPanel(String title) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        if (title != null && !title.isBlank()) {
            JLabel lblTitle = new JLabel(title);
            lblTitle.setFont(FONT_SECTION);
            lblTitle.setForeground(TEXT_PRIMARY);
            lblTitle.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT),
                    BorderFactory.createEmptyBorder(0, 0, 6, 0)
            ));
            card.add(lblTitle, BorderLayout.NORTH);
        }
        return card;
    }

    public static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static JTextField styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        Border inner = BorderFactory.createEmptyBorder(5, 8, 5, 8);
        Border outer = BorderFactory.createLineBorder(BORDER_LIGHT, 1);
        field.setBorder(BorderFactory.createCompoundBorder(outer, inner));
        return field;
    }

    public static <T> JComboBox<T> styleComboBox(JComboBox<T> comboBox) {
        comboBox.setFont(FONT_BODY);
        comboBox.setForeground(TEXT_PRIMARY);
        comboBox.setBackground(Color.WHITE);
        return comboBox;
    }

    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, BRAND_RED, BRAND_RED_HOVER, Color.WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        return createStyledButton(text, BTN_SECONDARY_BG, BTN_SECONDARY_HOVER, TEXT_PRIMARY);
    }

    private static JButton createStyledButton(String text, Color baseBg, Color hoverBg, Color fg) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(FONT_BUTTON);
        button.setBackground(baseBg);
        button.setForeground(fg);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(hoverBg);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseBg);
            }
        });
        return button;
    }

    public static void styleTable(JTable table, int... rightAlignCols) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setRowHeight(28);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(235, 238, 242));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(8, 0));

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_LABEL);
        header.setBackground(BG_HEADER_ROW);
        header.setForeground(TEXT_PRIMARY);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT));

        Set<Integer> rightAligned = new HashSet<>();
        for (int col : rightAlignCols) {
            rightAligned.add(col);
        }

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                setHorizontalAlignment(rightAligned.contains(column) ? SwingConstants.RIGHT : SwingConstants.LEFT);

                if (isSelected) {
                    setBackground(SELECTION_BG);
                    setForeground(TEXT_PRIMARY);
                } else {
                    setBackground(row % 2 == 0 ? BG_CARD : ROW_ALT);
                    setForeground(TEXT_PRIMARY);
                }
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);
    }

    // -------------------------------------------------------------------------
    // Formatting & Validation Helpers
    // -------------------------------------------------------------------------

    public static String formatAmount(BigDecimal amount) {
        return MONEY_FORMAT.format(amount != null ? amount : BigDecimal.ZERO);
    }

    public static String formatAmount(double amount) {
        return MONEY_FORMAT.format(amount);
    }

    public static String formatUGX(BigDecimal amount) {
        return "UGX " + formatAmount(amount);
    }

    public static String formatUGX(double amount) {
        return "UGX " + MONEY_FORMAT.format(amount);
    }

    public static String requireText(Component parent, JTextField field, String fieldName) {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            showWarning(parent, fieldName + " is required.");
            field.requestFocusInWindow();
            return null;
        }
        return value;
    }

    public static Integer parsePositiveInt(Component parent, JTextField field, String fieldName) {
        String raw = field.getText().trim().replace(",", "");
        try {
            int value = Integer.parseInt(raw);
            if (value <= 0) {
                showWarning(parent, fieldName + " must be greater than zero.");
                field.requestFocusInWindow();
                return null;
            }
            return value;
        } catch (NumberFormatException ex) {
            showWarning(parent, "Please enter a valid whole number for " + fieldName + ".");
            field.requestFocusInWindow();
            return null;
        }
    }

    public static Integer parseNonNegativeInt(Component parent, JTextField field, String fieldName) {
        String raw = field.getText().trim().replace(",", "");
        try {
            int value = Integer.parseInt(raw);
            if (value < 0) {
                showWarning(parent, fieldName + " cannot be negative.");
                field.requestFocusInWindow();
                return null;
            }
            return value;
        } catch (NumberFormatException ex) {
            showWarning(parent, "Please enter a valid whole number for " + fieldName + ".");
            field.requestFocusInWindow();
            return null;
        }
    }

    public static BigDecimal parseNonNegativeBigDecimal(Component parent, JTextField field, String fieldName) {
        String raw = field.getText().trim().replace(",", "");
        try {
            BigDecimal value = new BigDecimal(raw);
            if (value.compareTo(BigDecimal.ZERO) < 0) {
                showWarning(parent, fieldName + " must be zero or greater.");
                field.requestFocusInWindow();
                return null;
            }
            return value;
        } catch (NumberFormatException ex) {
            showWarning(parent, "Please enter a valid numeric amount for " + fieldName + ".");
            field.requestFocusInWindow();
            return null;
        }
    }

    public static void showInfo(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Validation Warning", JOptionPane.WARNING_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
