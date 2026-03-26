package com.biblioteca.DAO;

import com.biblioteca.manager.MongoDBManager;
import com.biblioteca.model.Libro;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class LibroDAO {

    private MongoCollection<Document> coleccion;

    public LibroDAO() {
        MongoDatabase db = MongoDBManager.getInstance().getDatabase();
        this.coleccion = db.getCollection("libros");
    }

    // ── INSERTAR ──────────────────────────────────────────
    public void insertar(Libro libro) {
        try {
            coleccion.insertOne(libroToDocument(libro));
            System.out.println("✅ Libro insertado: " + libro.getTitulo());
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al insertar libro: " + e.getMessage());
        }
    }

    // ── LISTAR TODOS ──────────────────────────────────────
    public List<Libro> listarTodos() {
        List<Libro> libros = new ArrayList<>();
        try (MongoCursor<Document> cursor = coleccion.find().iterator()) {
            while (cursor.hasNext()) libros.add(documentToLibro(cursor.next()));
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al listar libros: " + e.getMessage());
        }
        return libros;
    }

    // ── FILTRAR POR GÉNERO ────────────────────────────────
    public List<Libro> filtrarPorGenero(String genero) {
        List<Libro> libros = new ArrayList<>();
        try (MongoCursor<Document> cursor = coleccion.find(Filters.eq("genero", genero)).iterator()) {
            while (cursor.hasNext()) libros.add(documentToLibro(cursor.next()));
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al filtrar por género: " + e.getMessage());
        }
        return libros;
    }

    // ── FILTRAR POR AUTOR ID ──────────────────────────────
    public List<Libro> filtrarPorAutorId(ObjectId autorId) {
        List<Libro> libros = new ArrayList<>();
        try (MongoCursor<Document> cursor = coleccion.find(Filters.eq("autorId", autorId)).iterator()) {
            while (cursor.hasNext()) libros.add(documentToLibro(cursor.next()));
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al filtrar por autorId: " + e.getMessage());
        }
        return libros;
    }

    // ── BUSCAR POR ISBN ───────────────────────────────────
    public Libro buscarPorISBN(String isbn) {
        try {
            Document doc = coleccion.find(Filters.eq("isbn", isbn)).first();
            if (doc == null) throw new RuntimeException("⚠️ Libro no encontrado con ISBN: " + isbn);
            return documentToLibro(doc);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al buscar libro: " + e.getMessage());
        }
    }

    // ── BUSCAR POR ID ─────────────────────────────────────
    public Libro buscarPorId(ObjectId id) {
        try {
            Document doc = coleccion.find(Filters.eq("_id", id)).first();
            if (doc == null) throw new RuntimeException("⚠️ Libro no encontrado con ID: " + id);
            return documentToLibro(doc);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al buscar libro por ID: " + e.getMessage());
        }
    }

    // ── MODIFICAR CAMPO ───────────────────────────────────
    public void modificar(String isbn, String campo, Object nuevoValor) {
        try {
            UpdateResult result = coleccion.updateOne(
                Filters.eq("isbn", isbn),
                Updates.set(campo, nuevoValor)
            );
            if (result.getMatchedCount() == 0)
                throw new RuntimeException("⚠️ No se encontró libro con ISBN: " + isbn);
            System.out.println("✅ Libro actualizado correctamente.");
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al modificar libro: " + e.getMessage());
        }
    }

    // ── ELIMINAR POR ISBN ─────────────────────────────────
    public void eliminar(String isbn) {
        try {
            DeleteResult result = coleccion.deleteOne(Filters.eq("isbn", isbn));
            if (result.getDeletedCount() == 0)
                throw new RuntimeException("⚠️ No se encontró libro con ISBN: " + isbn);
            System.out.println("✅ Libro eliminado correctamente.");
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al eliminar libro: " + e.getMessage());
        }
    }

    // ── HELPERS PRIVADOS ──────────────────────────────────
    private Document libroToDocument(Libro libro) {
        return new Document()
            .append("isbn", libro.getIsbn())
            .append("titulo", libro.getTitulo())
            .append("autorId", libro.getAutorId())
            .append("anioPublicacion", libro.getAnioPublicacion())
            .append("genero", libro.getGenero())
            .append("disponible", libro.isDisponible());
    }

    private Libro documentToLibro(Document doc) {
        Libro libro = new Libro();
        libro.setId(doc.getObjectId("_id"));
        libro.setIsbn(doc.getString("isbn"));
        libro.setTitulo(doc.getString("titulo"));
        libro.setAutorId(doc.getObjectId("autorId"));
        libro.setAnioPublicacion(doc.getInteger("anioPublicacion", 0));
        libro.setGenero(doc.getString("genero"));
        libro.setDisponible(doc.getBoolean("disponible", true));
        return libro;
    }
}
