package com.printerqueue.gui;

import com.printerqueue.model.PrintJob;

import javax.swing.*;
import java.awt.*;
import java.util.Collections;
import java.util.List;

public class QueueVisualizationPanel extends JPanel {

    private List<PrintJob> jobs = Collections.emptyList();
    private static final int CARD_WIDTH = 140;
    private static final int CARD_HEIGHT = 78;
    private static final int GAP = 40;
    private static final int TOP_MARGIN = 46;

    public QueueVisualizationPanel() {
        setBackground(UITheme.BG_PANEL_ALT);
        setPreferredSize(new Dimension(100, 150));
    }

    public void setJobs(List<PrintJob> jobs) {
        this.jobs = jobs;
        // Only as wide as the cards need; the scroll pane adds a scrollbar solely when
        // there are more jobs than fit on screen (no stray empty scrollbar otherwise).
        int neededWidth = jobs.size() * (CARD_WIDTH + GAP) + GAP;
        setPreferredSize(new Dimension(neededWidth, 150));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (jobs.isEmpty()) {
            drawEmptyState(g2);
            return;
        }

        int x = GAP;
        int y = TOP_MARGIN;

        for (int i = 0; i < jobs.size(); i++) {
            PrintJob job = jobs.get(i);
            boolean isFront = (i == 0);
            boolean isRear = (i == jobs.size() - 1);

            drawCard(g2, x, y, job, isFront, isRear);

            if (i < jobs.size() - 1) {
                drawArrow(g2, x + CARD_WIDTH, y + CARD_HEIGHT / 2);
            }
            x += CARD_WIDTH + GAP;
        }
    }

    private void drawCard(Graphics2D g2, int x, int y, PrintJob job, boolean isFront, boolean isRear) {
        Color borderColor = isFront ? UITheme.CYAN : (isRear ? UITheme.INDIGO : UITheme.BORDER);

        g2.setColor(UITheme.BG_PANEL);
        g2.fillRoundRect(x, y, CARD_WIDTH, CARD_HEIGHT, 14, 14);
        g2.setStroke(new BasicStroke(isFront || isRear ? 2.4f : 1.2f));
        g2.setColor(borderColor);
        g2.drawRoundRect(x, y, CARD_WIDTH, CARD_HEIGHT, 14, 14);

        g2.setFont(UITheme.FONT_BODY_BOLD);
        g2.setColor(UITheme.TEXT_PRIMARY);
        drawCentered(g2, job.getJobId(), x, y + 24, CARD_WIDTH);

        g2.setFont(UITheme.FONT_SMALL);
        g2.setColor(UITheme.TEXT_SECONDARY);
        String name = job.getDocumentName();
        if (name.length() > 18) {
            name = name.substring(0, 16) + "..";
        }
        drawCentered(g2, name, x, y + 42, CARD_WIDTH);
        drawCentered(g2, job.getPages() + "p x " + job.getCopies() + "c", x, y + 60, CARD_WIDTH);

        // FRONT / REAR pointer labels above the card
        g2.setFont(UITheme.FONT_SMALL);
        if (isFront) {
            g2.setColor(UITheme.CYAN);
            drawCentered(g2, "FRONT", x, y - 10, CARD_WIDTH);
        }
        if (isRear) {
            g2.setColor(UITheme.INDIGO);
            String label = isFront ? "REAR (only job)" : "REAR";
            drawCentered(g2, label, x, y + CARD_HEIGHT + 20, CARD_WIDTH);
        }
    }

    private void drawArrow(Graphics2D g2, int startX, int yCenter) {
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(UITheme.TEXT_MUTED);
        int endX = startX + GAP - 10;
        g2.drawLine(startX, yCenter, endX, yCenter);
        g2.drawLine(endX, yCenter, endX - 8, yCenter - 5);
        g2.drawLine(endX, yCenter, endX - 8, yCenter + 5);
    }

    private void drawCentered(Graphics2D g2, String text, int x, int y, int width) {
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        g2.drawString(text, x + (width - textWidth) / 2, y);
    }

    private void drawEmptyState(Graphics2D g2) {
        g2.setFont(UITheme.FONT_BODY);
        g2.setColor(UITheme.TEXT_MUTED);
        String msg = "Queue is empty -- add a print job to see it appear here.";
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(msg);
        g2.drawString(msg, Math.max(10, (getWidth() - tw) / 2), getHeight() / 2);
    }
}
