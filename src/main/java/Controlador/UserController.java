package Controlador;

import Modelo.Casilla;
import Modelo.Item;
import Modelo.RegistroHistorial;
import Persistencia.GestorPersistenciaJson;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class UserController {
    private final List<Casilla> inventarioCasillas;
    private final List<RegistroHistorial> auditoria;
    private final GuardiaCasilla guardia;
    private final GestorPersistenciaJson persistencia;

    public UserController(
            List<Casilla> inventarioCasillas,
            List<RegistroHistorial> auditoria,
            GuardiaCasilla guardia,
            GestorPersistenciaJson persistencia
    ) {
        if (inventarioCasillas == null || auditoria == null || guardia == null || persistencia == null) {
            throw new IllegalArgumentException("Las dependencias de UserController no pueden ser nulas.");
        }
        this.inventarioCasillas = inventarioCasillas;
        this.auditoria = auditoria;
        this.guardia = guardia;
        this.persistencia = persistencia;
    }

    public void guardarItem(String idCasilla, Item item, String idUsuario) {
        guardia.validarItemParaIngreso(item);
        Casilla casilla = guardia.validarPropiedadCasilla(idCasilla, idUsuario);

        casilla.agregarItem(item);
        persistencia.guardarCasillas(inventarioCasillas);
        registrarAccion(
                idUsuario,
                "INGRESO_ITEM",
                "Agregó " + item.getNombre() + " (x" + item.getCantidad() + ") en " + casilla.getIdCasilla()
        );
    }

    public void retirarItem(String idCasilla, String idItem, String idUsuario) {
        Casilla casilla = guardia.validarPropiedadCasilla(idCasilla, idUsuario);

        boolean removido = casilla.removerItem(idItem);
        if (!removido) {
            throw new IllegalArgumentException("El objeto seleccionado no existe en la casilla " + casilla.getIdCasilla() + ".");
        }

        persistencia.guardarCasillas(inventarioCasillas);
        registrarAccion(idUsuario, "RETIRO_ITEM", "Retiró item ID " + idItem + " de " + casilla.getIdCasilla());
    }

    public List<GuardiaCasilla.ResultadoBusqueda> buscarUbicacionItem(String nombreItem) {
        return guardia.buscarObjetos(nombreItem);
    }

    public Optional<Casilla> buscarCasillaPorUsuario(String idUsuario) {
        return guardia.buscarCasillaDeUsuario(idUsuario);
    }

    public void reclamarCasilla(String idCasilla, String idUsuario) {
        Casilla casilla = guardia.validarAsignacionCasilla(idCasilla, idUsuario);

        casilla.ocupar(idUsuario.trim());
        persistencia.guardarCasillas(inventarioCasillas);
        registrarAccion(idUsuario, "AUTO_ASIGNACION", "Ocupó la casilla " + casilla.getIdCasilla());
    }

    public void liberarMiCasilla(String idCasilla, String idUsuario) {
        Casilla casilla = guardia.validarPropiedadCasilla(idCasilla, idUsuario);

        casilla.liberar();
        casilla.vaciarContenido();
        persistencia.guardarCasillas(inventarioCasillas);
        registrarAccion(idUsuario, "LIBERACION_USUARIO", "Liberó y vació la casilla " + casilla.getIdCasilla());
    }

    public List<Casilla> obtenerTodasLasCasillas() {
        return Collections.unmodifiableList(inventarioCasillas);
    }

    private void registrarAccion(String idUsuario, String accion, String detalle) {
        auditoria.add(new RegistroHistorial(idUsuario, accion, detalle));
    }
}