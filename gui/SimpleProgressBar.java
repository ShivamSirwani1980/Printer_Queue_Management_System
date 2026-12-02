package com.printerqueue.gui;

import javax.swing.*;
import java.awt.*;


public class SimpleProgressBar extends JPanel {

    private int value;      // 0..100
    private String label = "";

    public SimpleProgressBar() {
        Dimension size = new Dimension(100, 24);
        setPreferredSize(size);
        setMinimumSize(size);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 24)); // never let BoxLayout stretch this taller
        setOpaque(false);
    }

    public void setValue(int percent) {
        this.value = Math.max(0, Math.min(100, percent));
        repaint();
    }

    public void setLabelText(String text) {
        this.label = text == null ? "" : text;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int arc = Math.min(h, 10);

        // track (empty background)
        g2.setColor(UITheme.BG_PANEL_ALT);
        g2.fillRoundRect(0, 0, w, h, arc, arc);

        // filled portion
        int fillWidth = (int) (w * (value / 100.0));
        if (fillWidth > 0) {
            g2.setColor(UITheme.INDIGO);
            g2.fillRoundRect(0, 0, Math.max(fillWidth, h), h, arc, arc);
        }

        // border
        g2.setColor(UITheme.BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);

        // centered label text
        if (!label.isEmpty()) {
            g2.setFont(UITheme.FONT_BODY_BOLD);
            FontMetrics fm = g2.getFontMetrics();
            int textW = fm.stringWidth(label);
            int textX = Math.max(8, (w - textW) / 2);
            int textY = (h + fm.getAscent() - fm.getDescent()) / 2;
            // Draw with a subtle dark outline so the text stays readable whether
            // it sits over the filled (teal) or empty (dark) part of the bar.
            g2.setColor(new Color(0, 0, 0, 140));
            g2.drawString(label, textX + 1, textY + 1);
            g2.setColor(UITheme.TEXT_PRIMARY);
            g2.drawString(label, textX, textY);
        }

        g2.dispose();
    }
}
