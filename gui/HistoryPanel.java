package com.printerqueue.gui;

import com.printerqueue.manager.PrinterManager;
import com.printerqueue.model.PrintJob;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


public class HistoryPanel extends JPanel {

    private final PrinterManager manager;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField;
    private final JLabel countLabel;

    public HistoryPanel(PrinterManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_DARKEST);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UITheme.title("Print History"), BorderLayout.WEST);
        header.add(UITheme.muted("Completed and cancelled jobs (read-only record)"), BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(10, 10));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        searchField = new JTextField();
        UITheme.styleTextField(searchField);
        searchField.setPreferredSize(new Dimension(240, 30));
        searchField.getDocument().addDocumentListener(new SimpleDocListener(this::refresh));
        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchWrap.setOpaque(false);
        JLabel searchLbl = new JLabel("Search: ");
        searchLbl.setForeground(UITheme.TEXT_SECONDARY);
        searchWrap.add(searchLbl);
        searchWrap.add(searchField);
        toolbar.add(searchWrap, BorderLayout.WEST);

        countLabel = UITheme.muted("0 records");
        countLabel.setBorder(new EmptyBorder(0, 14, 0, 0));
        toolbar.add(countLabel, BorderLayout.CENTER);

        JButton clearBtn = UITheme.dangerButton("Clear History");
        clearBtn.addActionListener(e -> clearHistory());
        JPanel clearWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        clearWrap.setOpaque(false);
        clearWrap.add(clearBtn);
        toolbar.add(clearWrap, BorderLayout.EAST);

        card.add(toolbar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{
                "Job ID", "Document", "Pages", "Copies", "Submitted", "Completed", "Status"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        UITheme.styleScrollPane(scroll);
        scroll.setColumnHeaderView(table.getTableHeader());
        UITheme.setColumnWidths(table, 80, 170, 55, 60, 160, 160, 90);
        card.add(scroll, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);

        refresh();
    }

    private void clearHistory() {
        if (manager.getHistory().isEmpty()) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Permanently clear all " + manager.getHistory().size() + " history record(s)?",
                "Confirm Clear History", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            manager.clearHistory();
        }
    }

    /** Rebuilds the history table from the manager's current history list. */
    public void refresh() {
        tableModel.setRowCount(0);
        String needle = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        List<PrintJob> history = manager.getHistory();
        int shown = 0;
        for (PrintJob job : history) {
            if (!needle.isEmpty()
                    && !job.getJobId().toLowerCase().contains(needle)
                    && !job.getDocumentName().toLowerCase().contains(needle)) {
                continue;
            }
            tableModel.addRow(new Object[]{
                    job.getJobId(), job.getDocumentName(), job.getPages(), job.getCopies(),
                    job.getSubmissionTimeFormatted(), job.getCompletionTimeFormatted(), job.getStatus()
            });
            shown++;
        }
        countLabel.setText(shown + " of " + history.size() + " record(s)");
    }
}
