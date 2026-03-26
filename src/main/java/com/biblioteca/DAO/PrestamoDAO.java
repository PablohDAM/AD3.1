package com.biblioteca.DAO;

import com.biblioteca.manager.MongoDBManager;
import com.biblioteca.model.Prestamo;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PrestamoDAO {

    private MongoCollection<Document> coleccion;

    public PrestamoDAO() {
        coleccion = MongoDBManager.getInstance().getDatabase().getCollection("prestamos");
    }

    public void insertar(Prestamo prestamo) {
        try {
            coleccion.insertOne(prestamoToDocument(prestamo));
            System.out.println("✅ Préstamo registrado correctamente.");
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al registrar préstamo: " + e.getMessage());
        }
    }

    public List<Prestamo> listarTodos() {
        List<Prestamo> lista = new ArrayList<>();
        try (MongoCursor<Document> cursor = coleccion.find().iterator()) {
            while (cursor.hasNext()) lista.add(documentToPrestamo(cursor.next()));
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al listar préstamos: " + e.getMessage());
        }
        return lista;
    }

    public List<Prestamo> listarActivos() {
        List<Prestamo> lista = new ArrayList<>();
        try (MongoCursor<Document> cursor = coleccion.find(Filters.eq("activo", true)).iterator()) {
            while (cursor.hasNext()) lista.add(documentToPrestamo(cursor.next()));
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al listar préstamos activos: " + e.getMessage());
        }
        return lista;
    }

    public List<Prestamo> listarPorUsuario(ObjectId usuarioId) {
        List<Prestamo> lista = new ArrayList<>();
        try (MongoCursor<Document> cursor = coleccion.find(Filters.eq("usuarioId", usuarioId)).iterator()) {
            while (cursor.hasNext()) lista.add(documentToPrestamo(cursor.next()));
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al listar préstamos por usuario: " + e.getMessage());
        }
        return lista;
    }

    // Devuelve libro y marca préstamo como inactivo
    public void devolver(ObjectId prestamoId) {
        try {
            UpdateResult result = coleccion.updateOne(
                Filters.eq("_id", prestamoId),
                Updates.set("activo", false)
            );
            if (result.getMatchedCount() == 0)
                throw new RuntimeException("⚠️ No se encontró préstamo con ID: " + prestamoId);
            System.out.println("✅ Préstamo marcado como devuelto.");
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al devolver préstamo: " + e.getMessage());
        }
    }

    private Document prestamoToDocument(Prestamo p) {
        return new Document()
            .append("libroId", p.getLibroId())
            .append("usuarioId", p.getUsuarioId())
            .append("fechaInicio", p.getFechaInicio().toString())
            .append("fechaFin", p.getFechaFin().toString())
            .append("activo", p.isActivo());
    }

    private Prestamo documentToPrestamo(Document doc) {
        Prestamo p = new Prestamo();
        p.setId(doc.getObjectId("_id"));
        p.setLibroId(doc.getObjectId("libroId"));
        p.setUsuarioId(doc.getObjectId("usuarioId"));
        p.setFechaInicio(LocalDate.parse(doc.getString("fechaInicio")));
        p.setFechaFin(LocalDate.parse(doc.getString("fechaFin")));
        p.setActivo(doc.getBoolean("activo", true));
        return p;
    }
}
