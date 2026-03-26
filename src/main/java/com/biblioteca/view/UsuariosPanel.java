package com.biblioteca.view;

import com.biblioteca.DAO.UsuarioDAO;
import com.biblioteca.model.Usuario;
import org.bson.types.ObjectId;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UsuariosPanel extends JPanel {

    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    private JTable tabla;
    private DefaultTableModel modelo;

    public UsuariosPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ── TABLA ─────────────────────────────────────────
        String[] columnas = {"ID", "Nombre", "Apellidos", "Email", "Teléfono"};
        modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setRowHeight(24);
        tabla.getColumnModel().getColumn(0).setMinWidth(0);
        tabla.getColumnModel().getColumn(0).setMaxWidth(0);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(tabla), BorderLayout.CENTER);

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

        btnRefrescar.addActionListener(e -> cargarTabla());
        btnInsertar.addActionListener(e -> dialogoInsertar());
        btnModificar.addActionListener(e -> dialogoModificar());
        btnEliminar.addActionListener(e -> eliminar());

        cargarTabla();
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        usuarioDAO.listarTodos().forEach(u -> modelo.addRow(new Object[]{
            u.getId().toString(),
            u.getNombre(),
            u.getApellidos(),
            u.getEmail(),
            u.getTelefono()
        }));
    }

    private void dialogoInsertar() {
        JTextField fNombre    = new JTextField();
        JTextField fApellidos = new JTextField();
        JTextField fEmail     = new JTextField();
        JTextField fTelefono  = new JTextField();

        Object[] campos = {
            "Nombre:",    fNombre,
            "Apellidos:", fApellidos,
            "Email:",     fEmail,
            "Teléfono:",  fTelefono
        };

        int res = JOptionPane.showConfirmDialog(this, campos, "➕ Nuevo Usuario",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                if (fNombre.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "⚠️ El nombre es obligatorio.");
                    return;
                }
                usuarioDAO.insertar(new Usuario(
                    fNombre.getText().trim(),
                    fApellidos.getText().trim(),
                    fEmail.getText().trim(),
                    fTelefono.getText().trim()
                ));
                cargarTabla();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        }
    }

    private void dialogoModificar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this, "⚠️ Selecciona un usuario."); return; }

        String id = (String) modelo.getValueAt(fila, 0);
        JTextField fNombre    = new JTextField((String) modelo.getValueAt(fila, 1));
        JTextField fApellidos = new JTextField((String) modelo.getValueAt(fila, 2));
        JTextField fEmail     = new JTextField((String) modelo.getValueAt(fila, 3));
        JTextField fTelefono  = new JTextField((String) modelo.getValueAt(fila, 4));

        Object[] campos = {
            "Nombre:",    fNombre,
            "Apellidos:", fApellidos,
            "Email:",     fEmail,
            "Teléfono:",  fTelefono
        };

        int res = JOptionPane.showConfirmDialog(this, campos, "✏️ Modificar Usuario",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                ObjectId oid = new ObjectId(id);
                usuarioDAO.modificar(oid, "nombre",    fNombre.getText().trim());
                usuarioDAO.modificar(oid, "apellidos", fApellidos.getText().trim());
                usuarioDAO.modificar(oid, "email",     fEmail.getText().trim());
                usuarioDAO.modificar(oid, "telefono",  fTelefono.getText().trim());
                cargarTabla();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        }
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this, "⚠️ Selecciona un usuario."); return; }

        String nombre = (String) modelo.getValueAt(fila, 1);
        String id     = (String) modelo.getValueAt(fila, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Eliminar al usuario: " + nombre + "?",
            "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                usuarioDAO.eliminar(new ObjectId(id));
                cargarTabla();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        }
    }
}
