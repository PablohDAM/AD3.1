package com.biblioteca.model;

import org.bson.types.ObjectId;
import java.time.LocalDate;

public class Prestamo {
	private ObjectId id;
    private ObjectId libroId;
    private ObjectId usuarioId;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private boolean activo;

    // Campos informativos (para mostrar en listados)
    private String tituloLibro;
    private String nombreUsuario;

    public Prestamo() {}

    public Prestamo(ObjectId libroId, ObjectId usuarioId, LocalDate fechaInicio, LocalDate fechaFin) {
        this.libroId = libroId;
        this.usuarioId = usuarioId;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.activo = true;
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public ObjectId getLibroId() { return libroId; }
    public void setLibroId(ObjectId libroId) { this.libroId = libroId; }

    public ObjectId getUsuarioId() { return usuarioId; }
    public void setUsuarioId(ObjectId usuarioId) { this.usuarioId = usuarioId; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String getTituloLibro() { return tituloLibro; }
    public void setTituloLibro(String tituloLibro) { this.tituloLibro = tituloLibro; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    @Override
    public String toString() {
        return String.format(
            "📋 ID: %-25s | Libro: %-25s | Usuario: %-20s | Inicio: %s | Fin: %s | %s",
            id,
            tituloLibro != null ? tituloLibro : libroId.toString(),
            nombreUsuario != null ? nombreUsuario : usuarioId.toString(),
            fechaInicio, fechaFin,
            activo ? "🟢 Activo" : "🔴 Devuelto"
        );
    }

}
