package com.biblioteca.DAO;


import com.biblioteca.manager.MongoDBManager;
import com.biblioteca.model.Usuario;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    private MongoCollection<Document> coleccion;

    public UsuarioDAO() {
        coleccion = MongoDBManager.getInstance().getDatabase().getCollection("usuarios");
    }

    public void insertar(Usuario usuario) {
        try {
            coleccion.insertOne(usuarioToDocument(usuario));
            System.out.println("✅ Usuario registrado: " + usuario.getNombre() + " " + usuario.getApellidos());
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al insertar usuario: " + e.getMessage());
        }
    }

    public List<Usuario> listarTodos() {
        List<Usuario> lista = new ArrayList<>();
        try (MongoCursor<Document> cursor = coleccion.find().iterator()) {
            while (cursor.hasNext()) lista.add(documentToUsuario(cursor.next()));
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al listar usuarios: " + e.getMessage());
        }
        return lista;
    }

    public Usuario buscarPorId(ObjectId id) {
        try {
            Document doc = coleccion.find(Filters.eq("_id", id)).first();
            if (doc == null) throw new RuntimeException("⚠️ Usuario no encontrado con ID: " + id);
            return documentToUsuario(doc);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al buscar usuario: " + e.getMessage());
        }
    }

    public void modificar(ObjectId id, String campo, Object nuevoValor) {
        try {
            UpdateResult result = coleccion.updateOne(Filters.eq("_id", id), Updates.set(campo, nuevoValor));
            if (result.getMatchedCount() == 0)
                throw new RuntimeException("⚠️ No se encontró usuario con ID: " + id);
            System.out.println("✅ Usuario actualizado.");
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al modificar usuario: " + e.getMessage());
        }
    }

    public void eliminar(ObjectId id) {
        try {
            DeleteResult result = coleccion.deleteOne(Filters.eq("_id", id));
            if (result.getDeletedCount() == 0)
                throw new RuntimeException("⚠️ No se encontró usuario con ID: " + id);
            System.out.println("✅ Usuario eliminado.");
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al eliminar usuario: " + e.getMessage());
        }
    }

    private Document usuarioToDocument(Usuario usuario) {
        return new Document()
            .append("nombre", usuario.getNombre())
            .append("apellidos", usuario.getApellidos())
            .append("email", usuario.getEmail())
            .append("telefono", usuario.getTelefono());
    }

    private Usuario documentToUsuario(Document doc) {
        Usuario usuario = new Usuario();
        usuario.setId(doc.getObjectId("_id"));
        usuario.setNombre(doc.getString("nombre"));
        usuario.setApellidos(doc.getString("apellidos"));
        usuario.setEmail(doc.getString("email"));
        usuario.setTelefono(doc.getString("telefono"));
        return usuario;
    }
}
