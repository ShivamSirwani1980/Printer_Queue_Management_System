package com.printerqueue;

import com.printerqueue.gui.UITheme;

import javax.swing.*;
import java.awt.*;


public class Main {

    public static void main(String[] args) {
        installDarkNimbusTheme();

        SwingUtilities.invokeLater(() -> {
            com.printerqueue.gui.DashboardFrame frame = new com.printerqueue.gui.DashboardFrame();
            frame.setVisible(true);
        });
    }

    private static void installDarkNimbusTheme() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // If Nimbus is unavailable for some reason, Swing's cross-platform
            // default (Metal) is used instead -- still far more theme-friendly
            // than a native look and feel.
        }

        Color bg = UITheme.BG_DARKEST;
        Color panel = UITheme.BG_PANEL;
        Color panelAlt = UITheme.BG_PANEL_ALT;
        Color border = UITheme.BORDER;
        Color text = UITheme.TEXT_PRIMARY;
        Color textSecondary = UITheme.TEXT_SECONDARY;
        Color accent = UITheme.INDIGO;
        Color accentDark = UITheme.INDIGO_DARK;
        Color cyan = UITheme.CYAN;

        // --- Nimbus global palette keys (these drive most derived colors) ---
        UIManager.put("control", panelAlt);
        UIManager.put("info", panel);
        UIManager.put("nimbusBase", accentDark);
        UIManager.put("nimbusBlueGrey", panelAlt);
        UIManager.put("nimbusLightBackground", panel);
        UIManager.put("nimbusFocus", cyan);
        UIManager.put("nimbusSelectionBackground", accentDark);
        UIManager.put("nimbusSelectedText", Color.WHITE);
        UIManager.put("nimbusDisabledText", UITheme.TEXT_MUTED);
        UIManager.put("nimbusGreen", UITheme.SUCCESS);
        UIManager.put("nimbusOrange", UITheme.WARNING);
        UIManager.put("nimbusRed", UITheme.DANGER);
        UIManager.put("nimbusInfoBlue", cyan);
        UIManager.put("nimbusAlertYellow", UITheme.WARNING);
        UIManager.put("text", text);
        UIManager.put("textForeground", text);
        UIManager.put("textBackground", panelAlt);
        UIManager.put("background", bg);
        UIManager.put("menuText", text);
        UIManager.put("controlText", text);
        UIManager.put("infoText", text);

        // --- Explicit per-component overrides (defensive; harmless if unused) ---
        UIManager.put("Panel.background", panel);
        UIManager.put("OptionPane.background", panel);
        UIManager.put("OptionPane.messageForeground", text);
        UIManager.put("Button.background", panelAlt);
        UIManager.put("Button.foreground", text);
        UIManager.put("Label.foreground", text);
        UIManager.put("ComboBox.background", panelAlt);
        UIManager.put("ComboBox.foreground", text);
        UIManager.put("ComboBox.selectionBackground", accentDark);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("List.background", panelAlt);
        UIManager.put("List.foreground", text);
        UIManager.put("List.selectionBackground", accentDark);
        UIManager.put("List.selectionForeground", Color.WHITE);
        UIManager.put("TextField.background", panelAlt);
        UIManager.put("TextField.foreground", text);
        UIManager.put("TextField.caretForeground", text);
        UIManager.put("Spinner.background", panelAlt);
        UIManager.put("Spinner.foreground", text);
        UIManager.put("Table.background", panel);
        UIManager.put("Table.foreground", text);
        UIManager.put("Table.gridColor", border);
        UIManager.put("Table.selectionBackground", accentDark);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("TableHeader.background", panelAlt);
        UIManager.put("TableHeader.foreground", textSecondary);
        UIManager.put("ScrollBar.track", bg);
        UIManager.put("ScrollBar.thumb", border);
        UIManager.put("ToolTip.background", panelAlt);
        UIManager.put("ToolTip.foreground", text);
        UIManager.put("TabbedPane.background", panel);
        UIManager.put("TabbedPane.foreground", text);
        UIManager.put("SplitPane.background", bg);
        UIManager.put("SplitPaneDivider.background", bg);
    }
}
