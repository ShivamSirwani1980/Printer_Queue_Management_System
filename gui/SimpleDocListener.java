package com.printerqueue.gui;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * SimpleDocListener.java
 *
 * Small adapter so a search JTextField can run one Runnable on every
 * keystroke (insert, remove or full change) without three separate
 * anonymous classes being repeated in every panel that has a search box.
 */
public class SimpleDocListener implements DocumentListener {

    private final Runnable action;

    public SimpleDocListener(Runnable action) {
        this.action = action;
    }

    @Override
    public void insertUpdate(DocumentEvent e) {
        action.run();
    }

    @Override
    public void removeUpdate(DocumentEvent e) {
        action.run();
    }

    @Override
    public void changedUpdate(DocumentEvent e) {
        action.run();
    }
}
