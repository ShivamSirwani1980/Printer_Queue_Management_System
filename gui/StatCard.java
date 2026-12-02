package com.printerqueue.gui;

import javax.swing.*;
import java.awt.*;


public class StatCard extends JPanel {

    private final JLabel valueLabel;
    private final JLabel titleLabel;

    public StatCard(String title, String initialValue, Color accent) {
        setLayout(new BorderLayout(4, 6));
        setBackground(UITheme.BG_PANEL);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        setMinimumSize(new Dimension(130, 90));
        setPreferredSize(new Dimension(150, 100));

        // HTML label so a long title wraps onto a second line instead of being
        // clipped if the card ever ends up narrower than the text.
        titleLabel = new JLabel("<html><body style='width:110px'>" + title.toUpperCase() + "</body></html>");
        titleLabel.setFont(UITheme.FONT_SMALL);
        titleLabel.setForeground(UITheme.TEXT_MUTED);
        titleLabel.setToolTipText(title);

        valueLabel = new JLabel(initialValue);
        valueLabel.setFont(UITheme.FONT_STAT.deriveFont(22f));
        valueLabel.setForeground(accent != null ? accent : UITheme.TEXT_PRIMARY);

        JPanel accentBar = new JPanel();
        accentBar.setPreferredSize(new Dimension(36, 3));
        accentBar.setBackground(accent != null ? accent : UITheme.CYAN);

        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        add(accentBar, BorderLayout.SOUTH);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }
}
