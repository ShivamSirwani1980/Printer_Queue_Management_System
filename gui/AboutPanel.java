package com.printerqueue.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * AboutPanel.java
 *
 * Static "About this project" screen -- useful context for evaluators
 * during a college demonstration.
 */
public class AboutPanel extends JPanel {

    public AboutPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_DARKEST);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UITheme.title("About This Project"), BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout());

        String html = "<html><body style='width:640px'>"
                + "<h2 style='color:#E6EDF3'>Printer Queue Management System</h2>"
                + "<p style='color:#8B949E'>A Data Structures microproject demonstrating the <b>Queue</b> "
                + "data structure (FIFO) through a realistic printer-job simulation.</p>"
                + "<table style='color:#8B949E' cellpadding='4'>"
                + "<tr><td><b>Topic</b></td><td>Printer Queue Management System Using Queue Data Structure</td></tr>"
                + "<tr><td><b>Core Data Structure</b></td><td>Queue (custom circular array implementation)</td></tr>"
                + "<tr><td><b>Language</b></td><td>Java (JDK 8+)</td></tr>"
                + "<tr><td><b>GUI Toolkit</b></td><td>Java Swing</td></tr>"
                + "<tr><td><b>Student Name</b></td><td>Shivam Sirwani</td></tr>"
                + "<tr><td><b>Roll Number</b></td><td>67 (Division D7-C, Semester 3)</td></tr>"
                + "<tr><td><b>College</b></td><td>Vivekanand Education Society of Technology</td></tr>"
                + "<tr><td><b>Department</b></td><td>Computer Engineering</td></tr>"
                + "<tr><td><b>Guided By</b></td><td>Ms. Vidya Zope</td></tr>"
                + "</table>"
                                + "<h3 style='color:#E6EDF3'>Key Features</h3>"
                + "<ul style='color:#8B949E'>"
                + "<li>Custom circular-array Queue (enqueue, dequeue, peek, isEmpty, size, clear, removeJob)</li>"
                + "<li>Strict FIFO job processing, verified in the Queue Visualization screen</li>"
                + "<li>Live dashboard statistics computed from real application state</li>"
                + "<li>Printer simulation with Start / Pause / Resume / Process Next / Reset</li>"
                + "<li>Searchable pending queue and print history</li>"
                + "<li>Algorithms & Complexity reference screen for viva preparation</li>"
                + "</ul>"
                + "<p style='color:#6E7681'>Note: This application is a simulator built for academic purposes. "
                + "It does not send documents to a physical printer.</p>"
                + "</body></html>";

        JLabel body = new JLabel(html);
        body.setVerticalAlignment(SwingConstants.TOP);
        body.setBorder(new EmptyBorder(10, 14, 10, 14));
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
        scroll.getViewport().setBackground(UITheme.BG_PANEL);
        card.add(scroll, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
    }
}
