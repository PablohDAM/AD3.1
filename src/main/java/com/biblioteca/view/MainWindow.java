package com.biblioteca.view;

import com.biblioteca.manager.MongoDBManager;

import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {

    public MainWindow() {
        setTitle("📚 Biblioteca Digital");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        // Cierre limpio de MongoDB
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                MongoDBManager.getInstance().cerrar();
                System.exit(0);
            }
        });

        // Pestañas principales
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        tabs.addTab("📖 Libros",     new LibrosPanel());
        tabs.addTab("✍️ Autores",    new AutoresPanel());
        tabs.addTab("👤 Usuarios",   new UsuariosPanel());
        tabs.addTab("📋 Préstamos",  new PrestamosPanel());

        add(tabs);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainWindow::new);
    }
}
