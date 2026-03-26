package com.biblioteca;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import javax.swing.SwingUtilities;

import com.biblioteca.DAO.AutorDAO;
import com.biblioteca.DAO.LibroDAO;
import com.biblioteca.DAO.PrestamoDAO;
import com.biblioteca.DAO.UsuarioDAO;
import com.biblioteca.manager.MongoDBManager;
import com.biblioteca.model.Autor;
import com.biblioteca.model.Libro;
import com.biblioteca.model.Prestamo;
import com.biblioteca.model.Usuario;
import org.bson.types.ObjectId;

public class Main {

    private static LibroDAO libroDAO       = new LibroDAO();
    private static AutorDAO autorDAO       = new AutorDAO();
    private static UsuarioDAO usuarioDAO   = new UsuarioDAO();
    private static PrestamoDAO prestamoDAO = new PrestamoDAO();
    private static Scanner sc              = new Scanner(System.in);

    public static void main(String[] args) {    	
    	// Lanza la ventana Swing en paralelo
        SwingUtilities.invokeLater(() -> new com.biblioteca.view.MainWindow());
        
        System.out.println("╔══════════════════════════════════╗");
        System.out.println("║     📚 BIBLIOTECA DIGITAL        ║");
        System.out.println("╚══════════════════════════════════╝");

        int opcion;
        do {
            mostrarMenuPrincipal();
            opcion = leerInt("Elige una opción: ");

            switch (opcion) {
                case 1 -> menuLibros();
                case 2 -> menuAutores();
                case 3 -> menuUsuarios();
                case 4 -> menuPrestamos();
                case 0 -> System.out.println("👋 ¡Hasta pronto!");
                default -> System.out.println("⚠️ Opción no válida.");
            }
        } while (opcion != 0);

        MongoDBManager.getInstance().cerrar();
        sc.close();
    }

    // ══════════════════════════════════════════════════════
    //  MENÚ PRINCIPAL
    // ══════════════════════════════════════════════════════
    private static void mostrarMenuPrincipal() {
        System.out.println("\n┌──────────────────────────────────┐");
        System.out.println("│           MENÚ PRINCIPAL         │");
        System.out.println("├──────────────────────────────────┤");
        System.out.println("│  1. 📖 Gestión de Libros         │");
        System.out.println("│  2. ✍️  Gestión de Autores       │");
        System.out.println("│  3. 👤 Gestión de Usuarios       │");
        System.out.println("│  4. 📋 Gestión de Préstamos      │");
        System.out.println("│  0. 🚪 Salir                     │");
        System.out.println("└──────────────────────────────────┘");
    }

    // ══════════════════════════════════════════════════════
    //  MENÚ LIBROS
    // ══════════════════════════════════════════════════════
    private static void menuLibros() {
        int op;
        do {
            System.out.println("\n┌──────────────────────────────────┐");
            System.out.println("│         GESTIÓN DE LIBROS        │");
            System.out.println("├──────────────────────────────────┤");
            System.out.println("│  1. 📋 Listar todos              │");
            System.out.println("│  2. 🔍 Filtrar por género        │");
            System.out.println("│  3. 🔍 Filtrar por autor         │");
            System.out.println("│  4. ➕ Insertar libro            │");
            System.out.println("│  5. ✏️  Modificar libro          │");
            System.out.println("│  6. 🗑️  Eliminar libro           │");
            System.out.println("│  0. 🔙 Volver                    │");
            System.out.println("└──────────────────────────────────┘");
            op = leerInt("Elige una opción: ");

            switch (op) {
                case 1 -> listarLibros();
                case 2 -> filtrarLibrosPorGenero();
                case 3 -> filtrarLibrosPorAutor();
                case 4 -> insertarLibro();
                case 5 -> modificarLibro();
                case 6 -> eliminarLibro();
                case 0 -> System.out.println("🔙 Volviendo...");
                default -> System.out.println("⚠️ Opción no válida.");
            }
        } while (op != 0);
    }

    private static void listarLibros() {
        List<Libro> libros = libroDAO.listarTodos();
        if (libros.isEmpty()) {
            System.out.println("⚠️ No hay libros registrados.");
        } else {
            System.out.println("\n📚 LISTADO COMPLETO (" + libros.size() + " libros):");
            for (Libro l : libros) {
                // Enriquece con nombre autor si tiene autorId
                if (l.getAutorId() != null) {
                    try {
                        Autor a = autorDAO.buscarPorId(l.getAutorId());
                        l.setNombreAutor(a.getNombre() + " " + a.getApellidos());
                    } catch (Exception e) {
                        l.setNombreAutor("Desconocido");
                    }
                }
                System.out.println(l);
            }
        }
    }

    private static void filtrarLibrosPorGenero() {
        System.out.print("✏️  Género: ");
        String genero = sc.nextLine();
        List<Libro> libros = libroDAO.filtrarPorGenero(genero);
        if (libros.isEmpty()) System.out.println("⚠️ Sin resultados para: " + genero);
        else libros.forEach(System.out::println);
    }

    private static void filtrarLibrosPorAutor() {
        System.out.println("📋 Autores disponibles:");
        List<Autor> autores = autorDAO.listarTodos();
        if (autores.isEmpty()) { System.out.println("⚠️ No hay autores registrados."); return; }
        autores.forEach(System.out::println);
        System.out.print("Introduce el ID del autor: ");
        String idStr = sc.nextLine().trim();
        try {
            List<Libro> libros = libroDAO.filtrarPorAutorId(new ObjectId(idStr));
            if (libros.isEmpty()) System.out.println("⚠️ Sin libros para ese autor.");
            else libros.forEach(System.out::println);
        } catch (Exception e) {
            System.out.println("❌ ID no válido.");
        }
    }

    private static void insertarLibro() {
        System.out.println("\n➕ NUEVO LIBRO:");
        System.out.print("ISBN: ");
        String isbn = sc.nextLine();
        System.out.print("Título: ");
        String titulo = sc.nextLine();

        // Seleccionar autor de la lista
        List<Autor> autores = autorDAO.listarTodos();
        ObjectId autorId = null;
        if (!autores.isEmpty()) {
            System.out.println("📋 Autores disponibles:");
            autores.forEach(System.out::println);
            System.out.print("ID del autor (Enter para omitir): ");
            String idStr = sc.nextLine().trim();
            if (!idStr.isEmpty()) {
                try { autorId = new ObjectId(idStr); }
                catch (Exception e) { System.out.println("⚠️ ID inválido, se dejará sin autor."); }
            }
        } else {
            System.out.println("⚠️ No hay autores. Añade uno primero en Gestión de Autores.");
        }

        int anio = leerInt("Año de publicación: ");
        System.out.print("Género: ");
        String genero = sc.nextLine();

        try {
            libroDAO.insertar(new Libro(isbn, titulo, autorId, anio, genero));
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void modificarLibro() {
        System.out.print("\n✏️  ISBN del libro a modificar: ");
        String isbn = sc.nextLine();
        System.out.println("¿Qué campo?  1.Título  2.Año  3.Género  4.Disponibilidad");
        int campo = leerInt("Opción: ");
        try {
            switch (campo) {
                case 1 -> { System.out.print("Nuevo título: "); libroDAO.modificar(isbn, "titulo", sc.nextLine()); }
                case 2 -> { int anio = leerInt("Nuevo año: "); libroDAO.modificar(isbn, "anioPublicacion", anio); }
                case 3 -> { System.out.print("Nuevo género: "); libroDAO.modificar(isbn, "genero", sc.nextLine()); }
                case 4 -> {
                    Libro libro = libroDAO.buscarPorISBN(isbn);
                    boolean nuevo = !libro.isDisponible();
                    libroDAO.modificar(isbn, "disponible", nuevo);
                    System.out.println("Disponibilidad → " + (nuevo ? "✅ Disponible" : "❌ No disponible"));
                }
                default -> System.out.println("⚠️ Opción no válida.");
            }
        } catch (RuntimeException e) { System.out.println(e.getMessage()); }
    }

    private static void eliminarLibro() {
        System.out.print("\n🗑️  ISBN del libro a eliminar: ");
        String isbn = sc.nextLine();
        try { libroDAO.eliminar(isbn); }
        catch (RuntimeException e) { System.out.println(e.getMessage()); }
    }

    // ══════════════════════════════════════════════════════
    //  MENÚ AUTORES
    // ══════════════════════════════════════════════════════
    private static void menuAutores() {
        int op;
        do {
            System.out.println("\n┌──────────────────────────────────┐");
            System.out.println("│        GESTIÓN DE AUTORES        │");
            System.out.println("├──────────────────────────────────┤");
            System.out.println("│  1. 📋 Listar todos              │");
            System.out.println("│  2. ➕ Añadir autor              │");
            System.out.println("│  3. 🗑️  Eliminar autor           │");
            System.out.println("│  0. 🔙 Volver                    │");
            System.out.println("└──────────────────────────────────┘");
            op = leerInt("Elige una opción: ");

            switch (op) {
                case 1 -> autorDAO.listarTodos().forEach(System.out::println);
                case 2 -> insertarAutor();
                case 3 -> eliminarAutor();
                case 0 -> System.out.println("🔙 Volviendo...");
                default -> System.out.println("⚠️ Opción no válida.");
            }
        } while (op != 0);
    }

    private static void insertarAutor() {
        System.out.println("\n➕ NUEVO AUTOR:");
        System.out.print("Nombre: ");
        String nombre = sc.nextLine();
        System.out.print("Apellidos: ");
        String apellidos = sc.nextLine();
        System.out.print("Nacionalidad: ");
        String nacionalidad = sc.nextLine();
        try { autorDAO.insertar(new Autor(nombre, apellidos, nacionalidad)); }
        catch (RuntimeException e) { System.out.println(e.getMessage()); }
    }

    private static void eliminarAutor() {
        autorDAO.listarTodos().forEach(System.out::println);
        System.out.print("\n🗑️  ID del autor a eliminar: ");
        String idStr = sc.nextLine().trim();
        try { autorDAO.eliminar(new ObjectId(idStr)); }
        catch (Exception e) { System.out.println("❌ ID no válido o error: " + e.getMessage()); }
    }

    // ══════════════════════════════════════════════════════
    //  MENÚ USUARIOS
    // ══════════════════════════════════════════════════════
    private static void menuUsuarios() {
        int op;
        do {
            System.out.println("\n┌──────────────────────────────────┐");
            System.out.println("│       GESTIÓN DE USUARIOS        │");
            System.out.println("├──────────────────────────────────┤");
            System.out.println("│  1. 📋 Listar todos              │");
            System.out.println("│  2. ➕ Registrar usuario         │");
            System.out.println("│  3. ✏️  Modificar usuario        │");
            System.out.println("│  4. 🗑️  Eliminar usuario         │");
            System.out.println("│  0. 🔙 Volver                    │");
            System.out.println("└──────────────────────────────────┘");
            op = leerInt("Elige una opción: ");

            switch (op) {
                case 1 -> usuarioDAO.listarTodos().forEach(System.out::println);
                case 2 -> insertarUsuario();
                case 3 -> modificarUsuario();
                case 4 -> eliminarUsuario();
                case 0 -> System.out.println("🔙 Volviendo...");
                default -> System.out.println("⚠️ Opción no válida.");
            }
        } while (op != 0);
    }

    private static void insertarUsuario() {
        System.out.println("\n➕ NUEVO USUARIO:");
        System.out.print("Nombre: ");
        String nombre = sc.nextLine();
        System.out.print("Apellidos: ");
        String apellidos = sc.nextLine();
        System.out.print("Email: ");
        String email = sc.nextLine();
        System.out.print("Teléfono: ");
        String telefono = sc.nextLine();
        try { usuarioDAO.insertar(new Usuario(nombre, apellidos, email, telefono)); }
        catch (RuntimeException e) { System.out.println(e.getMessage()); }
    }

    private static void modificarUsuario() {
        usuarioDAO.listarTodos().forEach(System.out::println);
        System.out.print("\n✏️  ID del usuario a modificar: ");
        String idStr = sc.nextLine().trim();
        System.out.println("¿Qué campo?  1.Nombre  2.Apellidos  3.Email  4.Teléfono");
        int campo = leerInt("Opción: ");
        try {
            ObjectId id = new ObjectId(idStr);
            switch (campo) {
                case 1 -> { System.out.print("Nuevo nombre: "); usuarioDAO.modificar(id, "nombre", sc.nextLine()); }
                case 2 -> { System.out.print("Nuevos apellidos: "); usuarioDAO.modificar(id, "apellidos", sc.nextLine()); }
                case 3 -> { System.out.print("Nuevo email: "); usuarioDAO.modificar(id, "email", sc.nextLine()); }
                case 4 -> { System.out.print("Nuevo teléfono: "); usuarioDAO.modificar(id, "telefono", sc.nextLine()); }
                default -> System.out.println("⚠️ Opción no válida.");
            }
        } catch (Exception e) { System.out.println("❌ Error: " + e.getMessage()); }
    }

    private static void eliminarUsuario() {
        usuarioDAO.listarTodos().forEach(System.out::println);
        System.out.print("\n🗑️  ID del usuario a eliminar: ");
        String idStr = sc.nextLine().trim();
        try { usuarioDAO.eliminar(new ObjectId(idStr)); }
        catch (Exception e) { System.out.println("❌ Error: " + e.getMessage()); }
    }

    // ══════════════════════════════════════════════════════
    //  MENÚ PRÉSTAMOS
    // ══════════════════════════════════════════════════════
    private static void menuPrestamos() {
        int op;
        do {
            System.out.println("\n┌──────────────────────────────────┐");
            System.out.println("│       GESTIÓN DE PRÉSTAMOS       │");
            System.out.println("├──────────────────────────────────┤");
            System.out.println("│  1. 📋 Listar todos              │");
            System.out.println("│  2. 🟢 Listar activos            │");
            System.out.println("│  3. 👤 Listar por usuario        │");
            System.out.println("│  4. ➕ Nuevo préstamo            │");
            System.out.println("│  5. 🔄 Devolver libro            │");
            System.out.println("│  0. 🔙 Volver                    │");
            System.out.println("└──────────────────────────────────┘");
            op = leerInt("Elige una opción: ");

            switch (op) {
                case 1 -> listarPrestamos(prestamoDAO.listarTodos());
                case 2 -> listarPrestamos(prestamoDAO.listarActivos());
                case 3 -> listarPrestamosPorUsuario();
                case 4 -> nuevoPrestamo();
                case 5 -> devolverLibro();
                case 0 -> System.out.println("🔙 Volviendo...");
                default -> System.out.println("⚠️ Opción no válida.");
            }
        } while (op != 0);
    }

    private static void listarPrestamos(List<Prestamo> prestamos) {
        if (prestamos.isEmpty()) { System.out.println("⚠️ No hay préstamos."); return; }
        for (Prestamo p : prestamos) {
            // Enriquece con nombres
            try { Libro l = libroDAO.buscarPorId(p.getLibroId()); p.setTituloLibro(l.getTitulo()); } catch (Exception ignored) {}
            try { Usuario u = usuarioDAO.buscarPorId(p.getUsuarioId()); p.setNombreUsuario(u.getNombre() + " " + u.getApellidos()); } catch (Exception ignored) {}
            System.out.println(p);
        }
    }

    private static void listarPrestamosPorUsuario() {
        usuarioDAO.listarTodos().forEach(System.out::println);
        System.out.print("ID del usuario: ");
        String idStr = sc.nextLine().trim();
        try { listarPrestamos(prestamoDAO.listarPorUsuario(new ObjectId(idStr))); }
        catch (Exception e) { System.out.println("❌ ID no válido."); }
    }

    private static void nuevoPrestamo() {
        System.out.println("\n➕ NUEVO PRÉSTAMO:");

        // Seleccionar libro disponible
        List<Libro> libros = libroDAO.listarTodos().stream()
            .filter(Libro::isDisponible).toList();
        if (libros.isEmpty()) { System.out.println("⚠️ No hay libros disponibles."); return; }
        System.out.println("📚 Libros disponibles:");
        libros.forEach(System.out::println);
        System.out.print("ISBN del libro: ");
        String isbn = sc.nextLine().trim();

        // Seleccionar usuario
        List<Usuario> usuarios = usuarioDAO.listarTodos();
        if (usuarios.isEmpty()) { System.out.println("⚠️ No hay usuarios registrados."); return; }
        System.out.println("\n👤 Usuarios:");
        usuarios.forEach(System.out::println);
        System.out.print("ID del usuario: ");
        String usuarioIdStr = sc.nextLine().trim();

        System.out.print("Fecha fin (YYYY-MM-DD): ");
        String fechaFinStr = sc.nextLine().trim();

        try {
            Libro libro = libroDAO.buscarPorISBN(isbn);
            ObjectId usuarioId = new ObjectId(usuarioIdStr);
            LocalDate fechaFin = LocalDate.parse(fechaFinStr);

            // Crea préstamo y marca libro no disponible (transacción simulada)
            Prestamo prestamo = new Prestamo(libro.getId(), usuarioId, LocalDate.now(), fechaFin);
            prestamoDAO.insertar(prestamo);
            libroDAO.modificar(isbn, "disponible", false);
            System.out.println("✅ Préstamo registrado y libro marcado como no disponible.");

        } catch (Exception e) { System.out.println("❌ Error: " + e.getMessage()); }
    }

    private static void devolverLibro() {
        listarPrestamos(prestamoDAO.listarActivos());
        System.out.print("\n🔄 ID del préstamo a cerrar: ");
        String idStr = sc.nextLine().trim();
        try {
            ObjectId prestamoId = new ObjectId(idStr);
            Prestamo p = prestamoDAO.listarActivos().stream()
                .filter(pr -> pr.getId().equals(prestamoId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("⚠️ Préstamo no encontrado."));

            // Devuelve libro y cierra préstamo (transacción simulada)
            prestamoDAO.devolver(prestamoId);
            Libro libro = libroDAO.buscarPorId(p.getLibroId());
            libroDAO.modificar(libro.getIsbn(), "disponible", true);
            System.out.println("✅ Libro devuelto y marcado como disponible.");

        } catch (Exception e) { System.out.println("❌ Error: " + e.getMessage()); }
    }

    // ── HELPER ────────────────────────────────────────────
    private static int leerInt(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("⚠️ Introduce un número válido."); }
        }
    }
}
