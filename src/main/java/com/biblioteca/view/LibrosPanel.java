package com.biblioteca.view;

import com.biblioteca.DAO.AutorDAO;
import com.biblioteca.DAO.LibroDAO;
import com.biblioteca.model.Autor;
import com.biblioteca.model.Libro;
import org.bson.types.ObjectId;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.ArrayList;
import java.util.regex.Pattern;

public class LibrosPanel extends JPanel {

    private LibroDAO libroDAO = new LibroDAO();
    private AutorDAO autorDAO = new AutorDAO();

    private JTable tabla;
    private DefaultTableModel modelo;
    private TableRowSorter<DefaultTableModel> sorter;

    private JComboBox<String> cbFiltroGenero;
    private JComboBox<String> cbFiltroAutor;

    public LibrosPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ── PANEL FILTROS (NORTE) ──────────────────────────
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelFiltros.setBorder(BorderFactory.createTitledBorder("🔎 Filtros"));

        cbFiltroGenero = new JComboBox<>();
        cbFiltroGenero.setPreferredSize(new Dimension(150, 25));

        cbFiltroAutor = new JComboBox<>();
        cbFiltroAutor.setPreferredSize(new Dimension(180, 25));

        JButton btnFiltrar = new JButton("🔎 Filtrar");
        JButton btnLimpiar = new JButton("🧹 Limpiar");

        panelFiltros.add(new JLabel("Género:"));
        panelFiltros.add(cbFiltroGenero);
        panelFiltros.add(new JLabel("Autor:"));
        panelFiltros.add(cbFiltroAutor);
        panelFiltros.add(btnFiltrar);
        panelFiltros.add(btnLimpiar);

        add(panelFiltros, BorderLayout.NORTH);

        // ── TABLA (CENTRO) ────────────────────────────────
        String[] columnas = {"ID", "ISBN", "Título", "Autor", "Año", "Género", "Disponible"};
        modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tabla = new JTable(modelo);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setRowHeight(24);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabla.getColumnModel().getColumn(0).setMinWidth(0);
        tabla.getColumnModel().getColumn(0).setMaxWidth(0); // oculta columna ID
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Sorter para filtros
        sorter = new TableRowSorter<>(modelo);
        tabla.setRowSorter(sorter);

        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // ── BOTONES (SUR) ─────────────────────────────────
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
        btnFiltrar.addActionListener(e -> aplicarFiltro());
        btnLimpiar.addActionListener(e -> limpiarFiltros());

        // Filtro automático al cambiar combo
        cbFiltroGenero.addActionListener(e -> aplicarFiltro());
        cbFiltroAutor.addActionListener(e -> aplicarFiltro());

        cargarTabla();
    }

    // ── CARGA DATOS ───────────────────────────────────────
    private void cargarTabla() {
        modelo.setRowCount(0);
        List<Libro> libros = libroDAO.listarTodos();
        for (Libro l : libros) {
            String nombreAutor = "—";
            if (l.getAutorId() != null) {
                try {
                    Autor a = autorDAO.buscarPorId(l.getAutorId());
                    nombreAutor = a.getNombre() + " " + a.getApellidos();
                } catch (Exception ignored) {}
            }
            modelo.addRow(new Object[]{
                l.getId().toString(),
                l.getIsbn(),
                l.getTitulo(),
                nombreAutor,
                l.getAnioPublicacion(),
                l.getGenero(),
                l.isDisponible() ? "✅ Sí" : "❌ No"
            });
        }
        cargarFiltros();
    }

    // ── CARGA OPCIONES DE FILTRO ──────────────────────────
    private void cargarFiltros() {
        // Guarda selección actual para no perderla al recargar
        String generoActual = (String) cbFiltroGenero.getSelectedItem();
        String autorActual  = (String) cbFiltroAutor.getSelectedItem();

        cbFiltroGenero.removeAllItems();
        cbFiltroAutor.removeAllItems();

        cbFiltroGenero.addItem("Todos");
        cbFiltroAutor.addItem("Todos");

        Set<String> generos = new TreeSet<>();
        Set<String> autores = new TreeSet<>();

        for (int i = 0; i < modelo.getRowCount(); i++) {
            String g = modelo.getValueAt(i, 5).toString();
            String a = modelo.getValueAt(i, 3).toString();
            if (!g.isBlank()) generos.add(g);
            if (!a.equals("—")) autores.add(a);
        }

        generos.forEach(cbFiltroGenero::addItem);
        autores.forEach(cbFiltroAutor::addItem);

        // Restaura selección si sigue existiendo
        if (generoActual != null) cbFiltroGenero.setSelectedItem(generoActual);
        if (autorActual  != null) cbFiltroAutor.setSelectedItem(autorActual);
    }

    // ── APLICAR FILTRO ────────────────────────────────────
    private void aplicarFiltro() {
        List<RowFilter<Object, Object>> filtros = new ArrayList<>();

        String genero = (String) cbFiltroGenero.getSelectedItem();
        String autor  = (String) cbFiltroAutor.getSelectedItem();

        if (genero != null && !genero.equals("Todos")) {
            filtros.add(RowFilter.regexFilter(
                "^" + Pattern.quote(genero) + "$", 5)); // columna 5 = Género
        }
        if (autor != null && !autor.equals("Todos")) {
            filtros.add(RowFilter.regexFilter(
                "^" + Pattern.quote(autor) + "$", 3));  // columna 3 = Autor
        }

        sorter.setRowFilter(filtros.isEmpty() ? null : RowFilter.andFilter(filtros));
    }

    // ── LIMPIAR FILTROS ───────────────────────────────────
    private void limpiarFiltros() {
        cbFiltroGenero.setSelectedIndex(0);
        cbFiltroAutor.setSelectedIndex(0);
        sorter.setRowFilter(null);
    }

    // ── DIÁLOGO INSERTAR ──────────────────────────────────
    private void dialogoInsertar() {
        JTextField fIsbn   = new JTextField();
        JTextField fTitulo = new JTextField();
        JTextField fAnio   = new JTextField();
        JTextField fGenero = new JTextField();

        List<Autor> autores = autorDAO.listarTodos();
        JComboBox<String> cbAutor = new JComboBox<>();
        cbAutor.addItem("— Sin autor —");
        autores.forEach(a -> cbAutor.addItem(a.getNombre() + " " + a.getApellidos()));

        Object[] campos = {
            "ISBN:",   fIsbn,
            "Título:", fTitulo,
            "Autor:",  cbAutor,
            "Año:",    fAnio,
            "Género:", fGenero
        };

        int res = JOptionPane.showConfirmDialog(this, campos, "➕ Nuevo Libro",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                if (fIsbn.getText().trim().isEmpty() || fTitulo.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "⚠️ ISBN y Título son obligatorios.");
                    return;
                }
                ObjectId autorId = null;
                int indice = cbAutor.getSelectedIndex();
                if (indice > 0) {
                    autorId = autores.get(indice - 1).getId();
                }
                Libro libro = new Libro(
                    fIsbn.getText().trim(),
                    fTitulo.getText().trim(),
                    autorId,
                    Integer.parseInt(fAnio.getText().trim()),
                    fGenero.getText().trim()
                );
                libroDAO.insertar(libro);
                cargarTabla();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "❌ El año debe ser un número.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        }
    }

    // ── DIÁLOGO MODIFICAR ─────────────────────────────────
    private void dialogoModificar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "⚠️ Selecciona un libro de la tabla.");
            return;
        }

        // Convierte fila visible → fila modelo (importante con sorter activo)
        int filaModelo = tabla.convertRowIndexToModel(fila);

        String isbn = (String) modelo.getValueAt(filaModelo, 1);

        JTextField fTitulo = new JTextField((String) modelo.getValueAt(filaModelo, 2));
        JTextField fAnio   = new JTextField(modelo.getValueAt(filaModelo, 4).toString());
        JTextField fGenero = new JTextField((String) modelo.getValueAt(filaModelo, 5));
        JCheckBox  cbDisp  = new JCheckBox("Disponible",
            modelo.getValueAt(filaModelo, 6).equals("✅ Sí"));

        Object[] campos = {
            "Título:", fTitulo,
            "Año:",    fAnio,
            "Género:", fGenero,
            cbDisp
        };

        int res = JOptionPane.showConfirmDialog(this, campos, "✏️ Modificar Libro",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                libroDAO.modificar(isbn, "titulo",          fTitulo.getText().trim());
                libroDAO.modificar(isbn, "anioPublicacion", Integer.parseInt(fAnio.getText().trim()));
                libroDAO.modificar(isbn, "genero",          fGenero.getText().trim());
                libroDAO.modificar(isbn, "disponible",      cbDisp.isSelected());
                cargarTabla();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "❌ El año debe ser un número.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        }
    }

    // ── ELIMINAR ──────────────────────────────────────────
    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "⚠️ Selecciona un libro de la tabla.");
            return;
        }

        // Convierte fila visible → fila modelo
        int filaModelo = tabla.convertRowIndexToModel(fila);
        String isbn = (String) modelo.getValueAt(filaModelo, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Eliminar el libro con ISBN: " + isbn + "?",
            "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                libroDAO.eliminar(isbn);
                cargarTabla();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        }
    }
}
