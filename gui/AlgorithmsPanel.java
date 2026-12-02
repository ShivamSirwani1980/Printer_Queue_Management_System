package com.printerqueue.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;


public class AlgorithmsPanel extends JPanel {

    public AlgorithmsPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_DARKEST);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UITheme.title("Algorithms & Complexity"), BorderLayout.WEST);
        header.add(UITheme.muted("The theory behind PrintQueue.java, for quick revision before your viva"),
                BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(theoryCard());
        content.add(Box.createVerticalStrut(14));
        content.add(pseudocodeCard());
        content.add(Box.createVerticalStrut(14));
        content.add(complexityCard());
        content.add(Box.createVerticalStrut(14));
        content.add(glossaryCard());

        ScrollableWrapper wrapper = new ScrollableWrapper();
        wrapper.setOpaque(false);
        wrapper.add(content, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(UITheme.BG_DARKEST);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel theoryCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(8, 8));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(UITheme.heading("What is a Queue?"), BorderLayout.NORTH);
JLabel body = htmlPane("<html>A <b>Queue</b> is a linear data structure that follows the <b>FIFO (First In, First Out)</b> principle: the<br>first element added is the first element removed, exactly like people standing in a real queue at a printer. New<br>jobs join at the <b>REAR</b>; jobs leave from the <b>FRONT</b>. In this project, PrintQueue.java implements a<br>Queue manually using a <b>circular array</b>, so that both insertion and removal run in constant time without<br>shifting elements.</html>");
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel pseudocodeCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(8, 8));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(UITheme.heading("Pseudocode"), BorderLayout.NORTH);

        String pseudo =
                "ENQUEUE(job)\n" +
                "  1. IF queue is full THEN resize (grow array)\n" +
                "  2. array[rear] <- job\n" +
                "  3. rear <- (rear + 1) MOD capacity\n" +
                "  4. size <- size + 1\n\n" +
                "DEQUEUE()\n" +
                "  1. IF isEmpty() THEN report UNDERFLOW, stop\n" +
                "  2. job <- array[front]\n" +
                "  3. array[front] <- null\n" +
                "  4. front <- (front + 1) MOD capacity\n" +
                "  5. size <- size - 1\n" +
                "  6. RETURN job\n\n" +
                "PEEK()\n" +
                "  1. IF isEmpty() THEN RETURN null\n" +
                "  2. RETURN array[front]      // no removal\n\n" +
                "IS_EMPTY()\n" +
                "  1. RETURN (size == 0)";

        JTextArea area = new JTextArea(pseudo);
        area.setEditable(false);
        area.setFont(UITheme.FONT_MONO);
        area.setBackground(UITheme.BG_PANEL_ALT);
        area.setForeground(UITheme.TEXT_PRIMARY);
        area.setBorder(new EmptyBorder(12, 14, 12, 14));
        card.add(area, BorderLayout.CENTER);
        return card;
    }

    private JPanel complexityCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(8, 8));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(UITheme.heading("Time & Space Complexity"), BorderLayout.NORTH);

        String[] columns = {"Operation", "Time Complexity", "Notes"};
        Object[][] rows = {
                {"enqueue(job)", "O(1) amortized", "O(n) only on the rare array resize (doubling)"},
                {"dequeue()", "O(1)", "Direct index access via 'front'"},
                {"peek()", "O(1)", "Reads array[front], no removal"},
                {"isEmpty()", "O(1)", "Simple size == 0 check"},
                {"size()", "O(1)", "Maintained as a counter field"},
                {"removeJob(id)", "O(n)", "Must scan to find & rebuild preserving order"},
                {"clear()", "O(n)", "Must null out every slot for garbage collection"},
        };
        JTable table = new JTable(rows, columns) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        UITheme.styleTable(table);
        table.setRowHeight(30);
        JScrollPane sp = new JScrollPane(table);
        sp.setColumnHeaderView(table.getTableHeader());
        sp.setPreferredSize(new Dimension(100, 260));
        UITheme.styleScrollPane(sp);
        card.add(sp, BorderLayout.CENTER);

        JLabel spaceNote = new JLabel("Space Complexity: O(n) -- the array holds exactly as many slots as needed to store n pending jobs (plus spare capacity after a resize).");
        spaceNote.setFont(UITheme.FONT_SMALL);
        spaceNote.setForeground(UITheme.TEXT_MUTED);
        spaceNote.setBorder(new EmptyBorder(6, 2, 0, 2));
        card.add(spaceNote, BorderLayout.SOUTH);

        return card;
    }

    private JPanel glossaryCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(8, 8));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(UITheme.heading("Key Terms"), BorderLayout.NORTH);

        String html = "<html><b>FIFO:</b> First In, First Out -- the order jobs are added is the order they are processed.<br><br><b>Front / Rear:</b> Front is where jobs are removed from; Rear is where new jobs are added.<br><br><b>Enqueue / Dequeue:</b> Enqueue inserts at the rear; Dequeue removes from the front.<br><br><b>Underflow:</b> Attempting to dequeue/peek when the queue is empty -- handled safely here, never crashes.<br><br><b>Overflow:</b> Attempting to enqueue when a fixed-capacity queue is full. This project uses a dynamically<br>resizing circular array, so it grows instead of overflowing (a strict fixed-capacity version can be built by<br>disabling the resize step, see comments in PrintQueue.java).<br><br><b>Circular Queue:</b> An array-based queue where the front/rear indices wrap around (using the modulo operator)<br>to reuse freed slots at the start of the array.<br><br><b>Queue vs Stack:</b> A Queue is FIFO (first in, first out); a Stack is LIFO (last in, first out, like a pile<br>of plates). A printer must be FIFO so documents print in the order they were submitted -- fairness matters.<br><br><b>Real-world Queues:</b> Print spoolers, CPU task scheduling, call-center systems, ticket counters, web server<br>request handling, breadth-first search in graphs.</html>";
        JLabel body = htmlPane(html);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    /** Styled label for pre-wrapped HTML text (line breaks are inserted explicitly with <br>). */
    private static JLabel htmlPane(String html) {
        JLabel label = new JLabel(html);
        label.setFont(UITheme.FONT_BODY);
        label.setForeground(UITheme.TEXT_SECONDARY);
        label.setVerticalAlignment(SwingConstants.TOP);
        return label;
    }

    /** Panel that always matches the scroll pane's width, so wrapped text never needs a horizontal scrollbar. */
    private static class ScrollableWrapper extends JPanel implements Scrollable {
        ScrollableWrapper() { super(new BorderLayout()); }
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 120; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
