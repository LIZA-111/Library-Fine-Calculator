package com.library.main;

import com.library.gui.MainAppFrame;
import javax.swing.SwingUtilities;

/**
 * Main entry point for the Library Fine Calculator application.
 * This class ensures that the GUI is created and shown on the
 * Event Dispatch Thread (EDT).
 */
public class Main {
    public static void main(String[] args) {
        // Swing applications should always be run on the Event Dispatch Thread
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // Create and display the main application window
                new MainAppFrame().setVisible(true);
            }
        });
    }
}