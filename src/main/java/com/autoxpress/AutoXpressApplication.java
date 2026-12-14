package com.autoxpress;

import com.autoxpress.ui.AutoXpressGUI;
import com.autoxpress.ui.UITheme;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.*;


@SpringBootApplication
public class AutoXpressApplication {

    public static void main(String[] args) {
        try {
//            Match the OS theme
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
//          set the global font
        UITheme.setGlobalFontSize(16f);

        try {
//            start spring boot
            ConfigurableApplicationContext context = new SpringApplicationBuilder(AutoXpressApplication.class)
                    .headless(false)
                    .run(args);
//          lunch swing window
            SwingUtilities.invokeLater(() -> {
                AutoXpressGUI gui = context.getBean(AutoXpressGUI.class);
                gui.initAndShow(context);
            });
//            error handelling
        } catch (Exception ex) {
            ex.printStackTrace();
            SwingUtilities.invokeLater(() -> UITheme.showError(
                    null,
                    "Failed to start AutoXpress application.\n"
                            + "Please verify MySQL is running and check application.properties.\n\nDetails: "
                            + ex.getMessage()
            ));
        }
    }
}
