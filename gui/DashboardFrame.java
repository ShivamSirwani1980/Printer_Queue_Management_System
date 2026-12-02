package com.printerqueue.gui;

import com.printerqueue.manager.PrinterManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.Timer;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardFrame extends JFrame implements PrinterManager.PrinterListener {

    private final PrinterManager manager = new PrinterManager();

    private final OverviewPanel overviewPanel;
    private final QueuePanel queuePanel;
    private final HistoryPanel historyPanel;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea = new JPanel();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private final JLabel statusBarLabel = new JLabel(" Ready.");
    private Timer toastTimer;

    public DashboardFrame() {
        super("Printer Queue Management System - Data Structures Microproject");
        manager.setListener(this);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1150, 720));
        setSize(1320, 820);
        setLocationRelativeTo(null);
        setIconImage(buildAppIcon());
        getContentPane().setBackground(UITheme.BG_DARKEST);
        setLayout(new BorderLayout());
        setJMenuBar(buildMenuBar());

        overviewPanel = new OverviewPanel(manager);
        queuePanel = new QueuePanel(manager, this::refreshAll);
        historyPanel = new HistoryPanel(manager);
        AlgorithmsPanel algorithmsPanel = new AlgorithmsPanel();
        AboutPanel aboutPanel = new AboutPanel();

        contentArea.setLayout(cardLayout);
        contentArea.setBackground(UITheme.BG_DARKEST);
        contentArea.add(overviewPanel, "DASHBOARD");
        contentArea.add(queuePanel, "QUEUE");
        contentArea.add(wrapVisualizationOnly(), "VISUALIZATION");
        contentArea.add(historyPanel, "HISTORY");
        contentArea.add(algorithmsPanel, "ALGORITHMS");
        contentArea.add(aboutPanel, "ABOUT");

        add(buildSidebar(), BorderLayout.WEST);
        add(contentArea, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        showScreen("DASHBOARD");
        setActiveNav("DASHBOARD");
    }

    /** Draws a small printer-shaped taskbar/title-bar icon in code, so no image asset is needed. */
    private Image buildAppIcon() {
        int size = 32;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(UITheme.BG_PANEL_ALT);
        g.fill(new RoundRectangle2D.Float(0, 0, size, size, 8, 8));

        // printer body
        g.setColor(UITheme.INDIGO);
        g.fillRoundRect(5, 11, 22, 12, 4, 4);
        // paper slot
        g.setColor(UITheme.BG_PANEL_ALT);
        g.fillRect(9, 6, 14, 8);
        g.setColor(UITheme.TEXT_PRIMARY);
        g.fillRect(9, 6, 14, 2);
        // output tray / paper
        g.setColor(UITheme.TEXT_PRIMARY);
        g.fillRect(9, 21, 14, 6);
        // active light
        g.setColor(UITheme.CYAN);
        g.fillOval(21, 15, 3, 3);

        g.dispose();
        return img;
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(UITheme.BG_SIDEBAR);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER));

        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Exit Printer Queue Management System?",
                    "Confirm Exit", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        fileMenu.add(exitItem);

        JMenu viewMenu = new JMenu("View");
        String[][] screens = {
                {"Dashboard", "DASHBOARD"}, {"Print Queue", "QUEUE"}, {"Print History", "HISTORY"},
                {"Algorithms & Complexity", "ALGORITHMS"}, {"About Project", "ABOUT"}
        };
        for (String[] screen : screens) {
            JMenuItem item = new JMenuItem(screen[0]);
            item.addActionListener(e -> {
                showScreen(screen[1]);
                setActiveNav(screen[1]);
            });
            viewMenu.add(item);
        }

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> {
            showScreen("ABOUT");
            setActiveNav("ABOUT");
        });
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    /**
     * "Queue Visualization" has its own sidebar entry per the project
     * requirements, even though the visualization itself lives inside
     * QueuePanel (right next to the data it visualizes, so the two
     * never go out of sync). This wrapper simply jumps to that screen.
     */
    private JComponent wrapVisualizationOnly() {
        JPanel info = new JPanel(new BorderLayout());
        info.setBackground(UITheme.BG_DARKEST);
        info.setBorder(new EmptyBorder(20, 24, 20, 24));
        JLabel label = new JLabel("<html>The live Queue Visualization is shown directly inside the "
                + "<b>Print Queue</b> screen, right below the pending jobs table, so it always "
                + "stays in sync with the table and the printer controls.<br><br>"
                + "Redirecting you there now...</html>");
        label.setFont(UITheme.FONT_BODY);
        label.setForeground(UITheme.TEXT_SECONDARY);
        info.add(label, BorderLayout.NORTH);
        // Simplicity: clicking the nav item takes the user straight to Print Queue.
        return info;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(new EmptyBorder(22, 16, 22, 16));

        JLabel logo = new JLabel("<html><span style='color:#F2993D;font-size:18px;'>&#128424;</span> "
                + "<span style='color:#E6EDF3;font-size:15px;'><b>PrintQueue</b></span></html>");
        logo.setBorder(new EmptyBorder(0, 4, 4, 0));
        JLabel sub = new JLabel("Data Structures Microproject");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_MUTED);
        sub.setBorder(new EmptyBorder(0, 4, 24, 0));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(logo);
        sidebar.add(sub);

        addNavButton(sidebar, "DASHBOARD", "Dashboard");
        addNavButton(sidebar, "QUEUE", "Print Queue");
        addNavButton(sidebar, "VISUALIZATION", "Queue Visualization");
        addNavButton(sidebar, "HISTORY", "Print History");
        addNavButton(sidebar, "ALGORITHMS", "Algorithms & Complexity");
        addNavButton(sidebar, "ABOUT", "About Project");

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("<html>FIFO Queue Demo<br>v1.0</html>");
        footer.setFont(UITheme.FONT_SMALL);
        footer.setForeground(UITheme.TEXT_MUTED);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(footer);

        return sidebar;
    }

    private void addNavButton(JPanel sidebar, String key, String label) {
        JButton button = new JButton(label);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setFont(UITheme.FONT_BODY_BOLD);
        button.setBorder(new EmptyBorder(10, 14, 10, 10));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> {
            if (key.equals("VISUALIZATION")) {
                showScreen("QUEUE");
                setActiveNav("QUEUE");
            } else {
                showScreen(key);
                setActiveNav(key);
            }
        });
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(button);
        navButtons.put(key, button);
    }

    private void setActiveNav(String activeKey) {
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(activeKey);
            JButton b = entry.getValue();
            b.setOpaque(true);
            b.setBackground(active ? UITheme.BG_PANEL_ALT : UITheme.BG_SIDEBAR);
            b.setForeground(active ? UITheme.CYAN : UITheme.TEXT_SECONDARY);
        }
    }

    private void showScreen(String key) {
        cardLayout.show(contentArea, key);
        refreshAll();
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.BG_SIDEBAR);
        bar.setBorder(new EmptyBorder(6, 16, 6, 16));
        statusBarLabel.setFont(UITheme.FONT_SMALL);
        statusBarLabel.setForeground(UITheme.TEXT_MUTED);
        bar.add(statusBarLabel, BorderLayout.WEST);

        JLabel disclaimer = new JLabel("Printer simulator - no physical printer is used.");
        disclaimer.setFont(UITheme.FONT_SMALL);
        disclaimer.setForeground(UITheme.TEXT_MUTED);
        bar.add(disclaimer, BorderLayout.EAST);
        return bar;
    }

    private void showToast(String message) {
        statusBarLabel.setText(" " + message);
        statusBarLabel.setForeground(UITheme.CYAN);
        if (toastTimer != null) {
            toastTimer.stop();
        }
        toastTimer = new Timer(3500, e -> {
            statusBarLabel.setText(" Ready.");
            statusBarLabel.setForeground(UITheme.TEXT_MUTED);
        });
        toastTimer.setRepeats(false);
        toastTimer.start();
    }

    private void refreshAll() {
        overviewPanel.refresh();
        queuePanel.refreshTable();
        historyPanel.refresh();
    }

    // ---------------- PrinterManager.PrinterListener ----------------

    @Override
    public void onQueueChanged() {
        refreshAll();
    }

    @Override
    public void onHistoryChanged() {
        refreshAll();
    }

    @Override
    public void onStatusChanged() {
        refreshAll();
    }

    @Override
    public void onProgress(int percent) {
        overviewPanel.refresh();
    }

    @Override
    public void onMessage(String message) {
        showToast(message);
    }
}
