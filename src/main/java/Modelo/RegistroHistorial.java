package Modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RegistroHistorial {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String fechaHora;
    private final String idUsuario;
    private final String accion;
    private final String detalle;

    public RegistroHistorial(String idUsuario, String accion, String detalle) {
        this(LocalDateTime.now().format(FORMATO), idUsuario, accion, detalle);
    }

    public RegistroHistorial(String fechaHora, String idUsuario, String accion, String detalle) {
        if (fechaHora == null || fechaHora.isBlank()) {
            throw new IllegalArgumentException("La fecha y hora del registro no puede estar vacía.");
        }
        if (idUsuario == null || idUsuario.isBlank()) {
            throw new IllegalArgumentException("El ID de usuario del registro no puede estar vacío.");
        }
        if (accion == null || accion.isBlank()) {
            throw new IllegalArgumentException("La acción del registro no puede estar vacía.");
        }
        if (detalle == null || detalle.isBlank()) {
            throw new IllegalArgumentException("El detalle del registro no puede estar vacío.");
        }
        this.fechaHora = fechaHora;
        this.idUsuario = idUsuario.trim();
        this.accion = accion.trim();
        this.detalle = detalle.trim();
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public String getAccion() {
        return accion;
    }

    public String getDetalle() {
        return detalle;
    }

    @Override
    public String toString() {
        return String.format("[%s] Usuario: %s | Acción: %s | %s", fechaHora, idUsuario, accion, detalle);
    }
}