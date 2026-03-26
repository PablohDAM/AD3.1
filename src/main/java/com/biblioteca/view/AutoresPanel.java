package com.biblioteca.view;

import com.biblioteca.DAO.AutorDAO;
import com.biblioteca.model.Autor;
import org.bson.types.ObjectId;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AutoresPanel extends JPanel {

    private AutorDAO autorDAO = new AutorDAO();

    private JTable tabla;
    private DefaultTableModel modelo;

    public AutoresPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ── TABLA ─────────────────────────────────────────
        String[] columnas = {"ID", "Nombre", "Apellidos", "Nacionalidad"};
        modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setRowHeight(24);
        tabla.getColumnModel().getColumn(0).setMinWidth(0);
        tabla.getColumnModel().getColumn(0).setMaxWidth(0); // oculta columna ID
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tabla);
        add(scroll, BorderLayout.CENTER);

        // ── BOTONES ───────────────────────────────────────
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        JButton btnRefrescar = new JButton("🔄 Refrescar");
        JButton btnInsertar  = new JButton("➕ Añadir");
        JButton btnModificar = new JButton("✏️ Modificar");
        JButton btnEliminar  = new JButton("🗑️ Eliminar");

        botones.add(btnRefrescar);
        botones.add(btnInsertar);
        botones.add(btnModificar);
        botones.add(btnEliminar);
        add(botones, BorderLayout.SOUTH);

        // ── ACCIONES ──────────────────────────────────────
        btnRefrescar.addActionListener(e -> cargarTabla());
        btnInsertar.addActionListener(e -> dialogoInsertar());
        btnModificar.addActionListener(e -> dialogoModificar());
        btnEliminar.addActionListener(e -> eliminar());

        cargarTabla();
    }

    // ── CARGA DATOS ───────────────────────────────────────
    private void cargarTabla() {
        modelo.setRowCount(0);
        List<Autor> autores = autorDAO.listarTodos();
        for (Autor a : autores) {
            modelo.addRow(new Object[]{
                a.getId().toString(),
                a.getNombre(),
                a.getApellidos(),
                a.getNacionalidad()
            });
        }
    }

    // ── DIÁLOGO INSERTAR ──────────────────────────────────
    private void dialogoInsertar() {
        JTextField fNombre       = new JTextField();
        JTextField fApellidos    = new JTextField();
        JTextField fNacionalidad = new JTextField();

        Object[] campos = {
            "Nombre:",       fNombre,
            "Apellidos:",    fApellidos,
            "Nacionalidad:", fNacionalidad
        };

        int res = JOptionPane.showConfirmDialog(this, campos, "➕ Nuevo Autor",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                if (fNombre.getText().trim().isEmpty() || fApellidos.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "⚠️ Nombre y apellidos son obligatorios.");
                    return;
                }
                autorDAO.insertar(new Autor(
                    fNombre.getText().trim(),
                    fApellidos.getText().trim(),
                    fNacionalidad.getText().trim()
                ));
                cargarTabla();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        }
    }

    // ── DIÁLOGO MODIFICAR ─────────────────────────────────
    private void dialogoModificar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "⚠️ Selecciona un autor de la tabla.");
            return;
        }

        String id = (String) modelo.getValueAt(fila, 0);

        JTextField fNombre       = new JTextField((String) modelo.getValueAt(fila, 1));
        JTextField fApellidos    = new JTextField((String) modelo.getValueAt(fila, 2));
        JTextField fNacionalidad = new JTextField((String) modelo.getValueAt(fila, 3));

        Object[] campos = {
            "Nombre:",       fNombre,
            "Apellidos:",    fApellidos,
            "Nacionalidad:", fNacionalidad
        };

        int res = JOptionPane.showConfirmDialog(this, campos, "✏️ Modificar Autor",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                ObjectId objectId = new ObjectId(id);
                autorDAO.modificar(objectId, "nombre",       fNombre.getText().trim());
                autorDAO.modificar(objectId, "apellidos",    fApellidos.getText().trim());
                autorDAO.modificar(objectId, "nacionalidad", fNacionalidad.getText().trim());
                cargarTabla();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        }
    }

    // ── ELIMINAR ──────────────────────────────────────────
    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "⚠️ Selecciona un autor de la tabla.");
            return;
        }

        String nombre = (String) modelo.getValueAt(fila, 1);
        String id     = (String) modelo.getValueAt(fila, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Eliminar al autor: " + nombre + "?\n⚠️ Los libros de este autor perderán la referencia.",
            "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                autorDAO.eliminar(new ObjectId(id));
                cargarTabla();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        }
    }
}
