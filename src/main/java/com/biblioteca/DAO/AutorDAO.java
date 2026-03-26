package com.biblioteca.DAO;


import com.biblioteca.manager.MongoDBManager;
import com.biblioteca.model.Autor;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class AutorDAO {

    private MongoCollection<Document> coleccion;

    public AutorDAO() {
        coleccion = MongoDBManager.getInstance().getDatabase().getCollection("autores");
    }

    public void insertar(Autor autor) {
        try {
            coleccion.insertOne(autorToDocument(autor));
            System.out.println("✅ Autor insertado: " + autor.getNombre() + " " + autor.getApellidos());
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al insertar autor: " + e.getMessage());
        }
    }

    public List<Autor> listarTodos() {
        List<Autor> lista = new ArrayList<>();
        try (MongoCursor<Document> cursor = coleccion.find().iterator()) {
            while (cursor.hasNext()) lista.add(documentToAutor(cursor.next()));
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al listar autores: " + e.getMessage());
        }
        return lista;
    }

    public Autor buscarPorId(ObjectId id) {
        try {
            Document doc = coleccion.find(Filters.eq("_id", id)).first();
            if (doc == null) throw new RuntimeException("⚠️ Autor no encontrado con ID: " + id);
            return documentToAutor(doc);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al buscar autor: " + e.getMessage());
        }
    }
    
    public void modificar(ObjectId id, String campo, Object nuevoValor) {
        try {
            coleccion.updateOne(Filters.eq("_id", id), Updates.set(campo, nuevoValor));
            System.out.println("✅ Autor actualizado.");
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al modificar autor: " + e.getMessage());
        }
    }

    public void eliminar(ObjectId id) {
        try {
            DeleteResult result = coleccion.deleteOne(Filters.eq("_id", id));
            if (result.getDeletedCount() == 0)
                throw new RuntimeException("⚠️ No se encontró autor con ID: " + id);
            System.out.println("✅ Autor eliminado.");
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al eliminar autor: " + e.getMessage());
        }
    }

    private Document autorToDocument(Autor autor) {
        return new Document()
            .append("nombre", autor.getNombre())
            .append("apellidos", autor.getApellidos())
            .append("nacionalidad", autor.getNacionalidad());
    }

    private Autor documentToAutor(Document doc) {
        Autor autor = new Autor();
        autor.setId(doc.getObjectId("_id"));
        autor.setNombre(doc.getString("nombre"));
        autor.setApellidos(doc.getString("apellidos"));
        autor.setNacionalidad(doc.getString("nacionalidad"));
        return autor;
    }
}
