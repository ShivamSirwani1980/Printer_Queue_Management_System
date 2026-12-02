package com.printerqueue.gui;

import com.printerqueue.manager.PrinterManager;
import com.printerqueue.model.PrintJob;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;


public class OverviewPanel extends JPanel {

    private final PrinterManager manager;

    private final StatCard totalJobsCard = new StatCard("Total Jobs", "0", UITheme.TEXT_PRIMARY);
    private final StatCard pendingCard = new StatCard("Pending", "0", UITheme.CYAN);
    private final StatCard printingCard = new StatCard("Printing Now", "0", UITheme.WARNING);
    private final StatCard completedCard = new StatCard("Completed", "0", UITheme.SUCCESS);
    private final StatCard queueSizeCard = new StatCard("Queue Size", "0", UITheme.INDIGO);

    private final JLabel statusValue = new JLabel("IDLE");
    private final JLabel nextJobValue = new JLabel("--");
    private final JLabel currentJobValue = new JLabel("No job is currently printing.");
    private final JLabel pageProgressLabel = new JLabel(" ");
    private final SimpleProgressBar progressBar = new SimpleProgressBar();

    public OverviewPanel(PrinterManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_DARKEST);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UITheme.title("Dashboard"), BorderLayout.WEST);
        header.add(UITheme.muted("Live overview of the printer and its job queue"), BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        JPanel statsRow = new JPanel(new GridLayout(1, 5, 14, 0));
        statsRow.setOpaque(false);
        statsRow.add(totalJobsCard);
        statsRow.add(pendingCard);
        statsRow.add(printingCard);
        statsRow.add(completedCard);
        statsRow.add(queueSizeCard);
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsRow.setPreferredSize(new Dimension(100, 100));
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        center.add(statsRow);
        center.add(Box.createVerticalStrut(16));
        JPanel printerCard = buildPrinterCard();
        printerCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        printerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
        center.add(printerCard);
        center.add(Box.createVerticalGlue());

        add(new JScrollPane(center) {{
            setBorder(null);
            getViewport().setBackground(UITheme.BG_DARKEST);
            setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        }}, BorderLayout.CENTER);

        refresh();
    }

    private JPanel buildPrinterCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(12, 12));

        JPanel top = new JPanel(new GridLayout(1, 3, 24, 0));
        top.setOpaque(false);
        top.add(infoBlock("Printer Status", statusValue, UITheme.CYAN));
        top.add(infoBlock("Next Job to Print", nextJobValue, UITheme.INDIGO));
        top.add(infoBlock("Currently Printing", currentJobValue, UITheme.TEXT_PRIMARY));

        pageProgressLabel.setFont(UITheme.FONT_BODY_BOLD.deriveFont(15f));
        pageProgressLabel.setForeground(UITheme.CYAN);
        pageProgressLabel.setBorder(new EmptyBorder(0, 0, 6, 0));
        pageProgressLabel.setPreferredSize(new Dimension(100, 28));
        pageProgressLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        buttons.setPreferredSize(new Dimension(100, 52));

        JButton startBtn = UITheme.accentButton("Start Printing");
        startBtn.addActionListener(e -> manager.startPrinting());

        JButton pauseBtn = UITheme.secondaryButton("Pause");
        pauseBtn.addActionListener(e -> manager.pausePrinting());

        JButton resumeBtn = UITheme.secondaryButton("Resume");
        resumeBtn.addActionListener(e -> manager.resumePrinting());

        JButton nextBtn = UITheme.primaryButton("Process Next Job");
        nextBtn.addActionListener(e -> manager.processNextJob());

        JButton resetBtn = UITheme.dangerButton("Reset Printer");
        resetBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Reset the printer? Any job currently printing will be marked cancelled.",
                    "Confirm Reset", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                manager.resetPrinter();
            }
        });

        buttons.add(startBtn);
        buttons.add(pauseBtn);
        buttons.add(resumeBtn);
        buttons.add(nextBtn);
        buttons.add(resetBtn);

        JPanel centerStack = new JPanel();
        centerStack.setOpaque(false);
        centerStack.setLayout(new BoxLayout(centerStack, BoxLayout.Y_AXIS));
        pageProgressLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerStack.add(pageProgressLabel);
        centerStack.add(progressBar);
        centerStack.add(Box.createVerticalStrut(10));
        centerStack.add(buttons);
        centerStack.add(Box.createVerticalGlue());

        JLabel disclaimer = new JLabel("<html>This is a printer SIMULATOR for Data Structures learning purposes. "
                + "No file is actually sent to a physical printer.</html>");
        disclaimer.setFont(UITheme.FONT_SMALL);
        disclaimer.setForeground(UITheme.TEXT_MUTED);

        card.add(top, BorderLayout.NORTH);
        card.add(centerStack, BorderLayout.CENTER);
        card.add(disclaimer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel infoBlock(String title, JLabel valueLabel, Color accent) {
        JPanel p = new JPanel(new BorderLayout(2, 4));
        p.setOpaque(false);
        JLabel t = new JLabel(title.toUpperCase());
        t.setFont(UITheme.FONT_SMALL);
        t.setForeground(UITheme.TEXT_MUTED);
        valueLabel.setFont(UITheme.FONT_BODY_BOLD);
        valueLabel.setForeground(accent);
        p.add(t, BorderLayout.NORTH);
        p.add(valueLabel, BorderLayout.CENTER);
        return p;
    }

    /** Recomputes every statistic directly from PrinterManager / PrintQueue. Nothing here is hardcoded. */
    public void refresh() {
        int pending = manager.getPendingQueue().size();
        int completed = (int) manager.getHistory().stream()
                .filter(j -> j.getStatus() == PrintJob.Status.COMPLETED).count();
        boolean printingNow = manager.getCurrentlyPrinting() != null;
        int total = pending + manager.getHistory().size() + (printingNow ? 1 : 0);

        totalJobsCard.setValue(String.valueOf(total));
        pendingCard.setValue(String.valueOf(pending));
        printingCard.setValue(printingNow ? "1" : "0");
        completedCard.setValue(String.valueOf(completed));
        queueSizeCard.setValue(String.valueOf(pending));

        statusValue.setText(manager.getStatus().name());
        statusValue.setForeground(UITheme.statusColor(manager.getStatus().name()));

        PrintJob next = manager.peekNext();
        nextJobValue.setText(next == null ? "-- (queue empty)" : next.getJobId() + " - " + next.getDocumentName());

        PrintJob current = manager.getCurrentlyPrinting();
        currentJobValue.setText(current == null ? "No job is currently printing."
                : current.getJobId() + " - " + current.getDocumentName());

        int progressPct = manager.getProgressPercent();
        progressBar.setValue(progressPct);

        int currentSheet = manager.getCurrentSheetNumber();
        int totalSheets = manager.getTotalSheetsForCurrentJob();
        if (current == null || totalSheets <= 0) {
            pageProgressLabel.setText(" "); // keep a reserved line so the layout doesn't jump
            progressBar.setLabelText("Idle");
        } else {
            boolean paused = manager.getStatus() == PrinterManager.PrinterStatus.PAUSED;
            pageProgressLabel.setText((paused ? "Paused -- " : "Now printing ") + "page " + currentSheet
                    + " of " + totalSheets + " (" + current.getDocumentName() + ")");
            progressBar.setLabelText("Page " + currentSheet + " of " + totalSheets + "  --  " + progressPct + "%");
        }
    }
}
