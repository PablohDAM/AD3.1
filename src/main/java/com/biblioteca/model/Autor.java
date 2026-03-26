package com.biblioteca.model;

import org.bson.types.ObjectId;

public class Autor {
	private ObjectId id;
    private String nombre;
    private String apellidos;
    private String nacionalidad;

    public Autor() {}

    public Autor(String nombre, String apellidos, String nacionalidad) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.nacionalidad = nacionalidad;
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getNacionalidad() { return nacionalidad; }
    public void setNacionalidad(String nacionalidad) { this.nacionalidad = nacionalidad; }

    @Override
    public String toString() {
        return String.format("✍️  ID: %-25s | Nombre: %-20s | Apellidos: %-20s | Nacionalidad: %s",
            id, nombre, apellidos, nacionalidad);
    }
}
