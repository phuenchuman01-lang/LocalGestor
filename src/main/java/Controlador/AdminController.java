package Controlador;

import Modelo.Casilla;
import Modelo.Item;
import Modelo.RegistroHistorial;
import Persistencia.GestorPersistenciaJson;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AdminController {
    private final List<Casilla> inventarioCasillas;
    private final List<RegistroHistorial> auditoria;
    private final GuardiaCasilla guardia;
    private final GestorPersistenciaJson persistencia;

    public AdminController(
            List<Casilla> inventarioCasillas,
            List<RegistroHistorial> auditoria,
            GuardiaCasilla guardia,
            GestorPersistenciaJson persistencia
    ) {
        if (inventarioCasillas == null || auditoria == null || guardia == null || persistencia == null) {
            throw new IllegalArgumentException("Las dependencias de AdminController no pueden ser nulas.");
        }
        this.inventarioCasillas = inventarioCasillas;
        this.auditoria = auditoria;
        this.guardia = guardia;
        this.persistencia = persistencia;
    }

    public void agregarModuloCasillas(int cantidad, String prefijo, String idAdmin) {
        guardia.validarUsuarioExiste(idAdmin);
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad de casillas debe ser mayor a cero.");
        }
        if (prefijo == null || prefijo.isBlank()) {
            throw new IllegalArgumentException("El prefijo del módulo no puede estar vacío.");
        }

        String prefijoLimpio = prefijo.trim().toUpperCase();
        int creadas = 0;
        int indice = 1;

        while (creadas < cantidad) {
            String idCasilla = prefijoLimpio + "-" + indice;
            if (!guardia.existeCasilla(idCasilla)) {
                inventarioCasillas.add(new Casilla(idCasilla));
                creadas++;
            }
            indice++;
        }

        persistencia.guardarCasillas(inventarioCasillas);
        registrarAccion(idAdmin, "CREACION_MODULO", "Se agregaron " + cantidad + " casillas (" + prefijoLimpio + ")");
    }

    public void asignarCasilla(String idCasilla, String idUsuario, String idAdmin) {
        guardia.validarUsuarioExiste(idAdmin);
        Casilla casilla = guardia.validarAsignacionCasilla(idCasilla, idUsuario);

        casilla.ocupar(idUsuario.trim());
        persistencia.guardarCasillas(inventarioCasillas);
        registrarAccion(idAdmin, "ASIGNACION", "Casilla " + casilla.getIdCasilla() + " asignada a " + idUsuario.trim());
    }

    public void liberarCasilla(String idCasilla, String idAdmin) {
        guardia.validarUsuarioExiste(idAdmin);
        Casilla casilla = guardia.obtenerCasillaObligatoria(idCasilla);

        if (casilla.estaDisponible()) {
            throw new IllegalStateException("La casilla " + casilla.getIdCasilla() + " ya se encuentra disponible.");
        }

        String exDueno = casilla.getIdUsuarioAsignado();
        casilla.liberar();
        casilla.vaciarContenido();

        persistencia.guardarCasillas(inventarioCasillas);
        registrarAccion(idAdmin, "LIBERACION", "Liberó y vació casilla " + casilla.getIdCasilla() + " (Ex-dueño: " + exDueno + ")");
    }

    public void moverContenidoCasilla(String idOrigen, String idDestino, String idAdmin) {
        guardia.validarUsuarioExiste(idAdmin);
        Casilla origen = guardia.obtenerCasillaObligatoria(idOrigen);
        Casilla destino = guardia.obtenerCasillaObligatoria(idDestino);

        guardia.validarTraslado(origen, destino);

        String propietario = origen.getIdUsuarioAsignado();
        destino.ocupar(propietario);
        for (Item item : origen.getItems()) {
            destino.agregarItem(item);
        }
        origen.liberar();
        origen.vaciarContenido();

        persistencia.guardarCasillas(inventarioCasillas);
        registrarAccion(idAdmin, "TRASLADO", "Movió contenido de " + origen.getIdCasilla() + " hacia " + destino.getIdCasilla());
    }

    public void agregarItemComoAdmin(String idCasilla, Item item, String idAdmin) {
        guardia.validarUsuarioExiste(idAdmin);
        guardia.validarItemParaIngreso(item);
        Casilla casilla = guardia.obtenerCasillaObligatoria(idCasilla);

        casilla.agregarItem(item);
        persistencia.guardarCasillas(inventarioCasillas);
        registrarAccion(
                idAdmin,
                "INGRESO_ADMIN",
                "Agregó " + item.getNombre() + " (x" + item.getCantidad() + ") en " + casilla.getIdCasilla()
        );
    }

    public void retirarItemComoAdmin(String idCasilla, String idItem, String idAdmin) {
        guardia.validarUsuarioExiste(idAdmin);
        Casilla casilla = guardia.obtenerCasillaObligatoria(idCasilla);

        boolean removido = casilla.removerItem(idItem);
        if (!removido) {
            throw new IllegalArgumentException("El item con ID '" + idItem + "' no existe en la casilla " + casilla.getIdCasilla() + ".");
        }

        persistencia.guardarCasillas(inventarioCasillas);
        registrarAccion(idAdmin, "RETIRO_ADMIN", "Retiró item ID " + idItem + " de " + casilla.getIdCasilla());
    }

    public Casilla buscarCasillaPorId(String idCasilla) {
        return guardia.obtenerCasillaObligatoria(idCasilla);
    }

    public List<Casilla> obtenerTodasLasCasillas() {
        return Collections.unmodifiableList(inventarioCasillas);
    }

    public List<RegistroHistorial> verHistorial() {
        return Collections.unmodifiableList(new ArrayList<>(auditoria));
    }

    private void registrarAccion(String idUsuario, String accion, String detalle) {
        auditoria.add(new RegistroHistorial(idUsuario, accion, detalle));
    }
}