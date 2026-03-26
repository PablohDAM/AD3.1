package com.biblioteca.view;

import com.biblioteca.DAO.LibroDAO;
import com.biblioteca.DAO.PrestamoDAO;
import com.biblioteca.DAO.UsuarioDAO;
import com.biblioteca.model.Libro;
import com.biblioteca.model.Prestamo;
import com.biblioteca.model.Usuario;
import org.bson.types.ObjectId;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class PrestamosPanel extends JPanel {

    private PrestamoDAO prestamoDAO = new PrestamoDAO();
    private LibroDAO    libroDAO    = new LibroDAO();
    private UsuarioDAO  usuarioDAO  = new UsuarioDAO();

    private JTable tabla;
    private DefaultTableModel modelo;

    public PrestamosPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ── TABLA ─────────────────────────────────────────
        String[] columnas = {"ID", "Libro", "Usuario", "Fecha Inicio", "Fecha Fin", "Estado"};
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

        // ── FILTRO + BOTONES ──────────────────────────────
        JPanel sur = new JPanel(new BorderLayout());

        // Filtro activos/todos
        JPanel filtroPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JCheckBox chkSoloActivos = new JCheckBox("Mostrar solo activos", false);
        filtroPanel.add(chkSoloActivos);
        sur.add(filtroPanel, BorderLayout.NORTH);

        // Botones
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnRefrescar = new JButton("🔄 Refrescar");
        JButton btnNuevo     = new JButton("➕ Nuevo Préstamo");
        JButton btnDevolver  = new JButton("🔄 Devolver Libro");

        botones.add(btnRefrescar);
        botones.add(btnNuevo);
        botones.add(btnDevolver);
        sur.add(botones, BorderLayout.SOUTH);

        add(sur, BorderLayout.SOUTH);

        // ── ACCIONES ──────────────────────────────────────
        btnRefrescar.addActionListener(e -> cargarTabla(chkSoloActivos.isSelected()));
        chkSoloActivos.addActionListener(e -> cargarTabla(chkSoloActivos.isSelected()));
        btnNuevo.addActionListener(e -> dialogoNuevoPrestamo());
        btnDevolver.addActionListener(e -> devolverLibro());

        cargarTabla(false);
    }

    // ── CARGA DATOS ───────────────────────────────────────
    private void cargarTabla(boolean soloActivos) {
        modelo.setRowCount(0);
        List<Prestamo> lista = soloActivos
            ? prestamoDAO.listarActivos()
            : prestamoDAO.listarTodos();

        for (Prestamo p : lista) {
            String tituloLibro   = "—";
            String nombreUsuario = "—";
            try { tituloLibro   = libroDAO.buscarPorId(p.getLibroId()).getTitulo(); }   catch (Exception ignored) {}
            try {
                Usuario u = usuarioDAO.buscarPorId(p.getUsuarioId());
                nombreUsuario = u.getNombre() + " " + u.getApellidos();
            } catch (Exception ignored) {}

            modelo.addRow(new Object[]{
                p.getId().toString(),
                tituloLibro,
                nombreUsuario,
                p.getFechaInicio().toString(),
                p.getFechaFin().toString(),
                p.isActivo() ? "🟢 Activo" : "🔴 Devuelto"
            });
        }
    }

    // ── DIÁLOGO NUEVO PRÉSTAMO ────────────────────────────
    private void dialogoNuevoPrestamo() {
        // Libros disponibles
        List<Libro> librosDisp = libroDAO.listarTodos().stream()
            .filter(Libro::isDisponible).toList();
        if (librosDisp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ No hay libros disponibles.");
            return;
        }

        // Usuarios
        List<Usuario> usuarios = usuarioDAO.listarTodos();
        if (usuarios.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ No hay usuarios registrados.");
            return;
        }

        // ComboBox libros y usuarios
        JComboBox<String> cbLibro = new JComboBox<>();
        librosDisp.forEach(l -> cbLibro.addItem(l.getTitulo() + " [" + l.getIsbn() + "]"));

        JComboBox<String> cbUsuario = new JComboBox<>();
        usuarios.forEach(u -> cbUsuario.addItem(u.getNombre() + " " + u.getApellidos()));

        // ── SELECTOR DE FECHA ──────────────────────────────
        // Spinner con modelo de fecha (por defecto hoy + 15 días)
        SpinnerDateModel spinnerModel = new SpinnerDateModel(
            java.sql.Date.valueOf(LocalDate.now().plusDays(15)), // valor inicial
            java.sql.Date.valueOf(LocalDate.now()),              // mínimo: hoy
            null,                                                // sin máximo
            java.util.Calendar.DAY_OF_MONTH
        );
        JSpinner spinnerFecha = new JSpinner(spinnerModel);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinnerFecha, "yyyy-MM-dd");
        spinnerFecha.setEditor(editor);
        spinnerFecha.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Campo manual (sincronizado con el spinner)
        JTextField fFechaManual = new JTextField(LocalDate.now().plusDays(15).toString());
        fFechaManual.setToolTipText("Formato: YYYY-MM-DD");

        // Botón calendario: abre mini-calendario
        JButton btnCalendario = new JButton("📅 Seleccionar");

        // Panel fecha: spinner + botón
        JPanel panelFecha = new JPanel(new BorderLayout(5, 0));
        panelFecha.add(spinnerFecha, BorderLayout.CENTER);
        panelFecha.add(btnCalendario, BorderLayout.EAST);

        // Sincroniza spinner → campo manual
        spinnerFecha.addChangeListener(e -> {
            java.util.Date fecha = (java.util.Date) spinnerFecha.getValue();
            fFechaManual.setText(
                new java.text.SimpleDateFormat("yyyy-MM-dd").format(fecha)
            );
        });

        // Al pulsar botón calendario → abre diálogo con spinner grande
        btnCalendario.addActionListener(e -> {
            SpinnerDateModel calModel = new SpinnerDateModel(
                (java.util.Date) spinnerFecha.getValue(),
                java.sql.Date.valueOf(LocalDate.now()),
                null,
                java.util.Calendar.DAY_OF_MONTH
            );
            JSpinner calSpinner = new JSpinner(calModel);
            calSpinner.setEditor(new JSpinner.DateEditor(calSpinner, "dd MMMM yyyy"));
            calSpinner.setFont(new Font("Segoe UI", Font.BOLD, 16));
            calSpinner.setPreferredSize(new Dimension(220, 35));

            JPanel calPanel = new JPanel(new BorderLayout(10, 10));
            calPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            calPanel.add(new JLabel("📅 Selecciona la fecha de devolución:"), BorderLayout.NORTH);
            calPanel.add(calSpinner, BorderLayout.CENTER);

            int r = JOptionPane.showConfirmDialog(this, calPanel,
                "Seleccionar Fecha", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (r == JOptionPane.OK_OPTION) {
                spinnerFecha.setValue(calSpinner.getValue()); // actualiza spinner principal
            }
        });

        // Panel manual
        JPanel panelManual = new JPanel(new BorderLayout(5, 0));
        //panelManual.add(new JLabel("o escribe (YYYY-MM-DD): "), BorderLayout.WEST);
        //panelManual.add(fFechaManual, BorderLayout.CENTER);

        // Panel fecha completo
        JPanel panelFechaCompleto = new JPanel(new GridLayout(2, 1, 0, 5));
        panelFechaCompleto.add(panelFecha);
        panelFechaCompleto.add(panelManual);

        Object[] campos = {
            "Libro:",      cbLibro,
            "Usuario:",    cbUsuario,
            "Fecha fin:",  panelFechaCompleto
        };

        int res = JOptionPane.showConfirmDialog(this, campos, "➕ Nuevo Préstamo",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                Libro libro     = librosDisp.get(cbLibro.getSelectedIndex());
                Usuario usuario = usuarios.get(cbUsuario.getSelectedIndex());

                // Prioridad: si el campo manual tiene texto válido, úsalo; si no, usa el spinner
                LocalDate fechaFin;
                String textoManual = fFechaManual.getText().trim();
                try {
                    fechaFin = LocalDate.parse(textoManual);
                } catch (DateTimeParseException ex) {
                    // Fallback al spinner
                    java.util.Date fechaSpinner = (java.util.Date) spinnerFecha.getValue();
                    fechaFin = fechaSpinner.toInstant()
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDate();
                }

                if (fechaFin.isBefore(LocalDate.now())) {
                    JOptionPane.showMessageDialog(this, "❌ La fecha fin no puede ser anterior a hoy.");
                    return;
                }

                // Transacción simulada
                Prestamo prestamo = new Prestamo(
                    libro.getId(), usuario.getId(), LocalDate.now(), fechaFin
                );
                prestamoDAO.insertar(prestamo);
                libroDAO.modificar(libro.getIsbn(), "disponible", false);

                JOptionPane.showMessageDialog(this, "✅ Préstamo registrado hasta: " + fechaFin);
                cargarTabla(false);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        }
    }


    // ── DEVOLVER LIBRO ────────────────────────────────────
    private void devolverLibro() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "⚠️ Selecciona un préstamo de la tabla.");
            return;
        }

        String estado = (String) modelo.getValueAt(fila, 5);
        if (estado.equals("🔴 Devuelto")) {
            JOptionPane.showMessageDialog(this, "⚠️ Este libro ya fue devuelto.");
            return;
        }

        String tituloLibro = (String) modelo.getValueAt(fila, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Confirmar devolución de: " + tituloLibro + "?",
            "Confirmar devolución", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String prestamoId = (String) modelo.getValueAt(fila, 0);
                ObjectId oid = new ObjectId(prestamoId);

                // Obtiene préstamo activo para saber el libroId
                Prestamo prestamo = prestamoDAO.listarActivos().stream()
                    .filter(p -> p.getId().equals(oid))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Préstamo no encontrado."));

                // Transacción simulada: cierra préstamo + marca libro disponible
                prestamoDAO.devolver(oid);
                Libro libro = libroDAO.buscarPorId(prestamo.getLibroId());
                libroDAO.modificar(libro.getIsbn(), "disponible", true);

                JOptionPane.showMessageDialog(this, "✅ Libro devuelto correctamente.");
                cargarTabla(false);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        }
    }
}
