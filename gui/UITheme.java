package com.printerqueue.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class UITheme {

    private UITheme() { }

    // ---- Palette -------------------------------------------------
    public static final Color BG_DARKEST   = new Color(0x0D, 0x11, 0x17); // app background
    public static final Color BG_SIDEBAR   = new Color(0x0A, 0x0E, 0x14);
    public static final Color BG_PANEL     = new Color(0x16, 0x1B, 0x22); // card background
    public static final Color BG_PANEL_ALT = new Color(0x1F, 0x26, 0x2E);
    public static final Color BORDER       = new Color(0x30, 0x36, 0x3D);

    public static final Color INDIGO       = new Color(0x2D, 0xC2, 0xAE); // primary: teal
    public static final Color INDIGO_DARK  = new Color(0x17, 0x7E, 0x72); // primary, darker (borders/pressed)
    public static final Color CYAN         = new Color(0xF2, 0x99, 0x3D); // accent: warm amber (active / front / printing)
    public static final Color CYAN_DIM     = new Color(0xA8, 0x68, 0x1E); // accent, darker base for buttons

    public static final Color TEXT_PRIMARY   = new Color(0xE6, 0xED, 0xF3);
    public static final Color TEXT_SECONDARY = new Color(0x8B, 0x94, 0x9E);
    public static final Color TEXT_MUTED     = new Color(0x6E, 0x76, 0x81);

    public static final Color SUCCESS = new Color(0x3F, 0xB9, 0x50);
    public static final Color WARNING = new Color(0xE0, 0xC1, 0x4A); // pale gold -- distinct from the amber accent above
    public static final Color DANGER  = new Color(0xF8, 0x51, 0x49);

    // ---- Fonts -----------------------------------------------------
    public static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADING  = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_SUBHEAD  = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY     = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD= new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_MONO     = new Font("Consolas", Font.PLAIN, 13);
    public static final Font FONT_STAT     = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_SMALL    = new Font("Segoe UI", Font.PLAIN, 11);

    /** A JButton styled as a solid "primary" action button (indigo -> cyan accent). */
    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        styleButton(b, INDIGO, Color.WHITE, INDIGO_DARK);
        return b;
    }

    /** A JButton styled as a secondary / neutral action. */
    public static JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        styleButton(b, BG_PANEL_ALT, TEXT_PRIMARY, BORDER);
        return b;
    }

    /** A JButton styled for destructive actions (cancel / clear / reset). */
    public static JButton dangerButton(String text) {
        JButton b = new JButton(text);
        styleButton(b, new Color(0x3A, 0x1E, 0x27), DANGER, DANGER);
        return b;
    }

    /** A JButton styled with a cyan accent (used for "process" / "start" actions). */
    public static JButton accentButton(String text) {
        JButton b = new JButton(text);
        styleButton(b, CYAN_DIM, Color.WHITE, CYAN);
        return b;
    }

    private static void styleButton(JButton b, Color bg, Color fg, Color borderColor) {
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(FONT_BODY_BOLD);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1, true),
                new EmptyBorder(9, 18, 9, 18)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
    }

    /** Standard card-style panel: rounded-looking border, panel background, padding. */
    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(BG_PANEL);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(16, 18, 16, 18)));
        return p;
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_HEADING);
        l.setForeground(TEXT_PRIMARY);
        return l;
    }

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_TITLE);
        l.setForeground(TEXT_PRIMARY);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BODY);
        l.setForeground(TEXT_SECONDARY);
        return l;
    }

    /** Applies the dark theme to a JTable consistently across panels. */
    public static void styleTable(JTable table) {
        table.setBackground(BG_PANEL);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER);
        table.setSelectionBackground(INDIGO_DARK);
        table.setSelectionForeground(Color.WHITE);
        table.setRowHeight(28);
        table.setFont(FONT_BODY);
        table.setFillsViewportHeight(true);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.getTableHeader().setBackground(BG_PANEL_ALT);
        table.getTableHeader().setForeground(TEXT_SECONDARY);
        table.getTableHeader().setFont(FONT_SUBHEAD);
        table.getTableHeader().setReorderingAllowed(false);
    }

    public static void styleScrollPane(JScrollPane sp) {
        sp.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        sp.getViewport().setBackground(BG_PANEL);
    }

    public static void styleTextField(JTextField field) {
        field.setBackground(BG_PANEL_ALT);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
    }

    public static void styleComboBox(JComboBox<?> box) {
        // Nimbus paints combo boxes with its own light-grey gradient and ignores
        // setBackground(); the Basic UI honours our colors, so use it here.
        box.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                javax.swing.plaf.basic.BasicArrowButton b = new javax.swing.plaf.basic.BasicArrowButton(
                        SwingConstants.SOUTH, BG_PANEL_ALT, BORDER, TEXT_SECONDARY, BORDER);
                b.setBorder(BorderFactory.createLineBorder(BORDER));
                return b;
            }
        });
        box.setBackground(BG_PANEL_ALT);
        box.setForeground(TEXT_PRIMARY);
        box.setFont(FONT_BODY);
        box.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setBorder(new EmptyBorder(5, 8, 5, 8));
                l.setFont(FONT_BODY);
                l.setBackground(isSelected ? INDIGO_DARK : BG_PANEL_ALT);
                l.setForeground(isSelected ? Color.WHITE : TEXT_PRIMARY);
                return l;
            }
        });
    }

    public static void styleSpinner(JSpinner spinner) {
        spinner.setUI(new javax.swing.plaf.basic.BasicSpinnerUI() {
            @Override
            protected Component createNextButton() {
                JButton b = new javax.swing.plaf.basic.BasicArrowButton(
                        SwingConstants.NORTH, BG_PANEL_ALT, BORDER, TEXT_SECONDARY, BORDER);
                b.setName("Spinner.nextButton");
                installNextButtonListeners(b);
                return b;
            }

            @Override
            protected Component createPreviousButton() {
                JButton b = new javax.swing.plaf.basic.BasicArrowButton(
                        SwingConstants.SOUTH, BG_PANEL_ALT, BORDER, TEXT_SECONDARY, BORDER);
                b.setName("Spinner.previousButton");
                installPreviousButtonListeners(b);
                return b;
            }
        });
        spinner.setFont(FONT_BODY);
        spinner.setBackground(BG_PANEL_ALT);
        spinner.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JSpinner.DefaultEditor de = (JSpinner.DefaultEditor) editor;
            de.setBackground(BG_PANEL_ALT);
            de.getTextField().setBackground(BG_PANEL_ALT);
            de.getTextField().setForeground(TEXT_PRIMARY);
            de.getTextField().setCaretColor(TEXT_PRIMARY);
            de.getTextField().setBorder(new EmptyBorder(4, 8, 4, 8));
            de.getTextField().setHorizontalAlignment(JTextField.LEFT);
        }
    }

    /** Sets sensible preferred widths for a table's columns so text isn't cut off ("Assignm..."). */
    public static void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    public static Color statusColor(String status) {
        // Traditional switch statement (Java 8 compatible -- no switch expressions).
        switch (status) {
            case "PRINTING":
                return CYAN;
            case "PAUSED":
                return WARNING;
            case "COMPLETED":
                return SUCCESS;
            case "CANCELLED":
                return DANGER;
            default:
                return TEXT_SECONDARY; // IDLE / PENDING
        }
    }
}
