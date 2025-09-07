/*
 * UpartnerApp - Aplikasi Partner Project Kampus
 * Untuk Dosen dan Mahasiswa
 * 
 * @author ferdinandtj
 */

package org.Ferdinand.JavaApp;

import javax.swing.SwingUtilities;

import org.Ferdinand.JavaApp.gui.LoginFrame;

/**
 * Main class untuk aplikasi UpartnerApp
 * Aplikasi ini memungkinkan:
 * - Dosen untuk mengupload dan mengelola project
 * - Mahasiswa untuk apply ke project yang tersedia
 * - System approval/rejection untuk aplikasi mahasiswa
 * - Chat antar mahasiswa untuk kolaborasi
 */
public class JavaApp {

    public static void main(String[] args) {
        // Set Look and Feel
        SwingUtilities.invokeLater(() -> {
            // Start the application with default look and feel
            new LoginFrame().setVisible(true);
        });
    }
}
