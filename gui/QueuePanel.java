package com.printerqueue.gui;

import com.printerqueue.manager.PrinterManager;
import com.printerqueue.model.PrintJob;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


public class QueuePanel extends JPanel {

    private final PrinterManager manager;
    private final Runnable onChange; // callback to refresh dashboard stats elsewhere

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final QueueVisualizationPanel visualizationPanel;
    private final JTextField searchField;
    private final JLabel sizeLabel;

    private final JTextField nameField = new JTextField();
    private final JSpinner pagesSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final JSpinner copiesSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JComboBox<PrintJob.ColorMode> colorBox = new JComboBox<>(PrintJob.ColorMode.values());
    private final JComboBox<PrintJob.DuplexMode> duplexBox = new JComboBox<>(PrintJob.DuplexMode.values());

    public QueuePanel(PrinterManager manager, Runnable onChange) {
        this.manager = manager;
        this.onChange = onChange;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_DARKEST);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        add(buildHeader(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setBorder(null);
        split.setDividerSize(16);
        split.setOpaque(false);
        split.setContinuousLayout(true);
        split.setResizeWeight(0.0); // keep the form's width fixed; extra space goes to the right side

        JPanel formCard = buildFormCard();
        formCard.setMinimumSize(new Dimension(300, 300));
        formCard.setPreferredSize(new Dimension(330, 600));
        split.setLeftComponent(formCard);

        JPanel rightSide = new JPanel(new BorderLayout(0, 16));
        rightSide.setOpaque(false);

        tableModel = new DefaultTableModel(new Object[]{
                "Job ID", "Document", "Pages", "Copies", "Color", "Sided", "Submitted", "Status"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        JScrollPane tableScroll = new JScrollPane(table);
        UITheme.styleScrollPane(tableScroll);
        tableScroll.setColumnHeaderView(table.getTableHeader());
        UITheme.setColumnWidths(table, 80, 125, 52, 60, 55, 62, 115, 75);
        tableScroll.setPreferredSize(new Dimension(100, 230));

        JPanel tableCard = UITheme.card();
        tableCard.setLayout(new BorderLayout(10, 10));
        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        tableHeader.add(UITheme.heading("Pending Jobs"), BorderLayout.WEST);

        searchField = new JTextField();
        UITheme.styleTextField(searchField);
        searchField.setPreferredSize(new Dimension(220, 30));
        searchField.putClientProperty("JTextField.placeholderText", "Search by job id or name...");
        searchField.getDocument().addDocumentListener(new SimpleDocListener(this::refreshTable));
        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchWrap.setOpaque(false);
        searchWrap.add(UITheme.muted("Search (id or name):"));
        searchWrap.add(searchField);
        tableHeader.add(searchWrap, BorderLayout.EAST);

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(tableScroll, BorderLayout.CENTER);
        tableCard.add(buildTableActions(), BorderLayout.SOUTH);

        JPanel vizCard = UITheme.card();
        vizCard.setLayout(new BorderLayout(10, 10));
        JPanel vizHeader = new JPanel(new BorderLayout());
        vizHeader.setOpaque(false);
        vizHeader.add(UITheme.heading("Queue Visualization  (FRONT \u2192 ... \u2192 REAR)"), BorderLayout.WEST);
        sizeLabel = UITheme.muted("Size: 0");
        vizHeader.add(sizeLabel, BorderLayout.EAST);
        visualizationPanel = new QueueVisualizationPanel();
        JScrollPane vizScroll = new JScrollPane(visualizationPanel);
        vizScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        vizScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        UITheme.styleScrollPane(vizScroll);
        vizScroll.setPreferredSize(new Dimension(100, 190));
        vizScroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 12));
        vizCard.add(vizHeader, BorderLayout.NORTH);
        vizCard.add(vizScroll, BorderLayout.CENTER);

        JLabel eduNote = new JLabel("<html>enqueue() always inserts at the REAR; dequeue() always removes from the FRONT.<br>"
                + "This keeps the printer strictly First-In-First-Out.</html>");
        eduNote.setFont(UITheme.FONT_SMALL);
        eduNote.setForeground(UITheme.TEXT_MUTED);
        eduNote.setBorder(new EmptyBorder(8, 2, 0, 2));
        vizCard.add(eduNote, BorderLayout.SOUTH);

        rightSide.add(tableCard, BorderLayout.CENTER);
        rightSide.add(vizCard, BorderLayout.SOUTH);
        rightSide.setMinimumSize(new Dimension(520, 400));

        split.setRightComponent(rightSide);
        split.setDividerLocation(330); // fixed, predictable split on first paint (not the default 50/50)
        add(split, BorderLayout.CENTER);

        refreshTable();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UITheme.title("Print Queue"), BorderLayout.WEST);
        header.add(UITheme.muted("Submit new jobs and manage pending jobs (FIFO order)"), BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildFormCard() {
        JPanel card = UITheme.card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridx = 0;
        gc.weightx = 1;
        gc.insets = new Insets(6, 2, 6, 2);
        int row = 0;

        gc.gridy = row++;
        JLabel formTitle = UITheme.heading("Add Print Job");
        card.add(formTitle, gc);

        gc.gridy = row++;
        card.add(fieldLabel("Document Name"), gc);
        gc.gridy = row++;
        UITheme.styleTextField(nameField);
        card.add(nameField, gc);

        gc.gridy = row++;
        card.add(fieldLabel("Number of Pages"), gc);
        gc.gridy = row++;
        UITheme.styleSpinner(pagesSpinner);
        card.add(pagesSpinner, gc);

        gc.gridy = row++;
        card.add(fieldLabel("Number of Copies"), gc);
        gc.gridy = row++;
        UITheme.styleSpinner(copiesSpinner);
        card.add(copiesSpinner, gc);

        gc.gridy = row++;
        card.add(fieldLabel("Color Mode"), gc);
        gc.gridy = row++;
        UITheme.styleComboBox(colorBox);
        card.add(colorBox, gc);

        gc.gridy = row++;
        card.add(fieldLabel("Sided"), gc);
        gc.gridy = row++;
        UITheme.styleComboBox(duplexBox);
        card.add(duplexBox, gc);

        gc.gridy = row++;
        gc.insets = new Insets(18, 2, 6, 2);
        JButton addButton = UITheme.primaryButton("Add to Queue (Enqueue)");
        addButton.addActionListener(e -> submitJob());
        addButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(addButton, gc);

        gc.gridy = row++;
        gc.insets = new Insets(0, 2, 6, 2);
        JLabel note = new JLabel("<html>Document name cannot be blank;<br>pages and copies must be positive numbers.</html>");
        note.setFont(UITheme.FONT_SMALL);
        note.setForeground(UITheme.TEXT_MUTED);
        card.add(note, gc);

        gc.gridy = row;
        gc.weighty = 1;
        card.add(Box.createVerticalGlue(), gc);

        return card;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_SUBHEAD);
        l.setForeground(UITheme.TEXT_SECONDARY);
        return l;
    }

    private JPanel buildTableActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);

        JButton processNext = UITheme.accentButton("Process Next (Dequeue)");
        processNext.addActionListener(e -> {
            manager.processNextJob();
        });

        JButton cancelSelected = UITheme.dangerButton("Cancel Selected");
        cancelSelected.addActionListener(e -> cancelSelected());

        JButton clearQueue = UITheme.dangerButton("Clear Queue");
        clearQueue.addActionListener(e -> {
            if (manager.getPendingQueue().isEmpty()) {
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Remove all " + manager.getPendingQueue().size() + " pending job(s) from the queue?",
                    "Confirm Clear Queue", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                manager.clearPendingQueue();
            }
        });

        actions.add(processNext);
        actions.add(cancelSelected);
        actions.add(clearQueue);
        return actions;
    }

    private void submitJob() {
        try {
            String name = nameField.getText();
            int pages = (Integer) pagesSpinner.getValue();
            int copies = (Integer) copiesSpinner.getValue();
            PrintJob.ColorMode color = (PrintJob.ColorMode) colorBox.getSelectedItem();
            PrintJob.DuplexMode duplex = (PrintJob.DuplexMode) duplexBox.getSelectedItem();

            PrintJob job = manager.submitJob(name, pages, copies, color, duplex);

            nameField.setText("");
            pagesSpinner.setValue(1);
            copiesSpinner.setValue(1);

            JOptionPane.showMessageDialog(this,
                    "Job " + job.getJobId() + " (" + job.getDocumentName() + ") added to the rear of the queue.",
                    "Job Submitted", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a pending job first.", "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        String jobId = (String) tableModel.getValueAt(modelRow, 0);

        PrintJob job = manager.getPendingQueue().toList().stream()
                .filter(j -> j.getJobId().equals(jobId)).findFirst().orElse(null);
        if (job == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel job " + jobId + " (" + job.getDocumentName() + ")?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        boolean removed = manager.getPendingQueue().removeJob(jobId);
        if (removed) {
            manager.recordCancellation(job);
            refreshTable();
            if (onChange != null) onChange.run();
        }
    }

    /** Rebuilds the table and visualization from the current PrintQueue state. Call after any change. */
    public void refreshTable() {
        tableModel.setRowCount(0);
        List<PrintJob> jobs = manager.getPendingQueue().search(searchField.getText());
        for (PrintJob job : jobs) {
            tableModel.addRow(new Object[]{
                    job.getJobId(), job.getDocumentName(), job.getPages(), job.getCopies(),
                    job.getColorMode() == PrintJob.ColorMode.COLOR ? "Color" : "B&W",
                    job.getDuplexMode() == PrintJob.DuplexMode.DOUBLE_SIDED ? "Double" : "Single",
                    job.getSubmissionTimeShort(), job.getStatus()
            });
        }
        visualizationPanel.setJobs(manager.getPendingQueue().toList());
        sizeLabel.setText("Size: " + manager.getPendingQueue().size()
                + "  /  Array capacity: " + manager.getPendingQueue().capacity());
    }
}
