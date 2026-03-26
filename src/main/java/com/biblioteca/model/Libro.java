package com.biblioteca.model;

import org.bson.types.ObjectId;

public class Libro {

    private ObjectId id;
    private String isbn;
    private String titulo;
    private ObjectId autorId;
    private String nombreAutor; 
    private int anioPublicacion;
    private String genero;
    private boolean disponible;

    public Libro() {}

    public Libro(String isbn, String titulo, ObjectId autorId, int anioPublicacion, String genero) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autorId = autorId;
        this.anioPublicacion = anioPublicacion;
        this.genero = genero;
        this.disponible = true;
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public ObjectId getAutorId() { return autorId; }
    public void setAutorId(ObjectId autorId) { this.autorId = autorId; }

    public String getNombreAutor() { return nombreAutor; }
    public void setNombreAutor(String nombreAutor) { this.nombreAutor = nombreAutor; }

    public int getAnioPublicacion() { return anioPublicacion; }
    public void setAnioPublicacion(int anioPublicacion) { this.anioPublicacion = anioPublicacion; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    @Override
    public String toString() {
        return String.format(
            "📖 ISBN: %-15s | Título: %-25s | Autor: %-20s | Año: %d | Género: %-12s | Disponible: %s",
            isbn, titulo,
            nombreAutor != null ? nombreAutor : (autorId != null ? autorId.toString() : "N/A"),
            anioPublicacion, genero, disponible ? "✅ Sí" : "❌ No"
        );
    }
}
