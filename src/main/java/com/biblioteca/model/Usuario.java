package com.biblioteca.model;

import org.bson.types.ObjectId;

public class Usuario {
	private ObjectId id;
    private String nombre;
    private String apellidos;
    private String email;
    private String telefono;

    public Usuario() {}

    public Usuario(String nombre, String apellidos, String email, String telefono) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.telefono = telefono;
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    @Override
    public String toString() {
        return String.format("👤 ID: %-25s | Nombre: %-10s %-15s | Email: %-25s | Tel: %s",
            id, nombre, apellidos, email, telefono);
    }
}
