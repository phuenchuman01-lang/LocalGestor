package Controlador;

import Modelo.Casilla;
import Modelo.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class GuardiaCasilla {

    public record ResultadoBusqueda(String idCasilla, Item item) {
    }

    private final AuthController authController;
    private final List<Casilla> inventarioCasillas;

    public GuardiaCasilla(AuthController authController, List<Casilla> inventarioCasillas) {
        if (authController == null) {
            throw new IllegalArgumentException("AuthController no puede ser nulo en GuardiaCasilla.");
        }
        if (inventarioCasillas == null) {
            throw new IllegalArgumentException("El inventario de casillas no puede ser nulo en GuardiaCasilla.");
        }
        this.authController = authController;
        this.inventarioCasillas = inventarioCasillas;
    }

    public void validarUsuarioExiste(String idUsuario) {
        if (idUsuario == null || idUsuario.isBlank()) {
            throw new IllegalArgumentException("El ID de usuario no puede estar vacío.");
        }
        if (!authController.existeUsuario(idUsuario)) {
            throw new IllegalArgumentException("El usuario '" + idUsuario.trim() + "' no está registrado en el sistema.");
        }
    }

    public boolean existeCasilla(String idCasilla) {
        if (idCasilla == null || idCasilla.isBlank()) {
            return false;
        }
        String idLimpio = idCasilla.trim();
        return inventarioCasillas.stream()
                .anyMatch(c -> c.getIdCasilla().equalsIgnoreCase(idLimpio));
    }

    public Casilla obtenerCasillaObligatoria(String idCasilla) {
        if (idCasilla == null || idCasilla.isBlank()) {
            throw new IllegalArgumentException("El ID de la casilla no puede estar vacío.");
        }
        String idLimpio = idCasilla.trim();
        return inventarioCasillas.stream()
                .filter(c -> c.getIdCasilla().equalsIgnoreCase(idLimpio))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("La casilla '" + idLimpio + "' no existe en el sistema."));
    }

    public Optional<Casilla> buscarCasillaDeUsuario(String idUsuario) {
        if (idUsuario == null || idUsuario.isBlank()) {
            return Optional.empty();
        }
        String idLimpio = idUsuario.trim();
        return inventarioCasillas.stream()
                .filter(c -> !c.estaDisponible() && c.getIdUsuarioAsignado().equalsIgnoreCase(idLimpio))
                .findFirst();
    }

    public void validarUsuarioSinCasilla(String idUsuario) {
        Optional<Casilla> casillaActual = buscarCasillaDeUsuario(idUsuario);
        if (casillaActual.isPresent()) {
            throw new IllegalStateException(
                    "El usuario '" + idUsuario.trim() + "' ya tiene asignada la casilla " + casillaActual.get().getIdCasilla() + "."
            );
        }
    }

    public Casilla validarAsignacionCasilla(String idCasilla, String idUsuario) {
        validarUsuarioExiste(idUsuario);
        Casilla casilla = obtenerCasillaObligatoria(idCasilla);

        if (!casilla.estaDisponible()) {
            throw new IllegalStateException(
                    "La casilla " + casilla.getIdCasilla() + " ya está ocupada por '" + casilla.getIdUsuarioAsignado() + "'."
            );
        }
        validarUsuarioSinCasilla(idUsuario);
        return casilla;
    }

    public Casilla validarPropiedadCasilla(String idCasilla, String idUsuario) {
        validarUsuarioExiste(idUsuario);
        Casilla casilla = obtenerCasillaObligatoria(idCasilla);

        if (casilla.estaDisponible() || !casilla.getIdUsuarioAsignado().equalsIgnoreCase(idUsuario.trim())) {
            throw new IllegalStateException(
                    "El usuario '" + idUsuario.trim() + "' no es propietario de la casilla " + casilla.getIdCasilla() + "."
            );
        }
        return casilla;
    }

    public void validarTraslado(Casilla origen, Casilla destino) {
        if (origen == null || destino == null) {
            throw new IllegalArgumentException("Las casillas de origen y destino no pueden ser nulas.");
        }
        if (origen.getIdCasilla().equalsIgnoreCase(destino.getIdCasilla())) {
            throw new IllegalArgumentException("La casilla de origen y la casilla de destino no pueden ser la misma.");
        }
        if (origen.estaDisponible()) {
            throw new IllegalStateException("La casilla de origen (" + origen.getIdCasilla() + ") está libre; no hay nada que mover.");
        }
        if (!destino.estaDisponible()) {
            throw new IllegalStateException(
                    "La casilla de destino (" + destino.getIdCasilla() + ") ya está ocupada por '" + destino.getIdUsuarioAsignado() + "'."
            );
        }
    }

    public void validarItemParaIngreso(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("El objeto a ingresar no puede ser nulo.");
        }
        if (item.getNombre() == null || item.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del objeto no puede estar vacío.");
        }
        if (item.getCantidad() <= 0) {
            throw new IllegalArgumentException("La cantidad del objeto debe ser mayor a cero.");
        }
    }

    public String normalizarTextoBusqueda(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El texto de búsqueda no puede estar vacío.");
        }
        return texto.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
    }

    public List<ResultadoBusqueda> buscarObjetos(String nombreBuscado) {
        String terminoNormalizado = normalizarTextoBusqueda(nombreBuscado);
        List<ResultadoBusqueda> coincidencias = new ArrayList<>();

        for (Casilla casilla : inventarioCasillas) {
            for (Item item : casilla.getItems()) {
                String nombreItemNormalizado = normalizarTextoBusqueda(item.getNombre());
                if (nombreItemNormalizado.contains(terminoNormalizado)) {
                    coincidencias.add(new ResultadoBusqueda(casilla.getIdCasilla(), item));
                }
            }
        }
        return Collections.unmodifiableList(coincidencias);
    }
}