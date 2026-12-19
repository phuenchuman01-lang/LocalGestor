package Controlador;

import Modelo.Casilla;
import Modelo.Item;
import Modelo.RegistroHistorial;
import Persistencia.GestorPersistenciaJson;
import Vista.AppRouter;
import Vista.DialogoUI;
import Vista.TemaUI;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

public class AppController {
    private static final int CANTIDAD_CASILLAS_INICIALES = 10;
    private static final String PREFIJO_INICIAL = "LAB-";
    private static final String USUARIO_DEMO = "user01";
    private static final String ITEM_DEMO_NOMBRE = "Microscopio Óptico";
    private static final int ITEM_DEMO_CANTIDAD = 1;

    public void iniciar() {
        SwingUtilities.invokeLater(this::arrancarAplicacion);
    }

    private void arrancarAplicacion() {
        TemaUI.aplicarTemaGlobal();
        try {
            AppRouter router = construirSistema();
            router.irAlLogin();
        } catch (RuntimeException ex) {
            mostrarErrorCritico(ex);
        }
    }

    private AppRouter construirSistema() {
        GestorPersistenciaJson persistencia = new GestorPersistenciaJson();
        AuthController auth = new AuthController(persistencia);
        List<Casilla> inventario = cargarOInicializarInventario(persistencia);
        List<RegistroHistorial> auditoria = new ArrayList<>();

        GuardiaCasilla guardia = new GuardiaCasilla(auth, inventario);
        AdminController adminCtrl = new AdminController(inventario, auditoria, guardia, persistencia);
        UserController userCtrl = new UserController(inventario, auditoria, guardia, persistencia);

        return new AppRouter(auth, adminCtrl, userCtrl);
    }

    private List<Casilla> cargarOInicializarInventario(GestorPersistenciaJson persistencia) {
        List<Casilla> inventario = persistencia.cargarCasillas();
        if (inventario.isEmpty()) {
            for (int i = 1; i <= CANTIDAD_CASILLAS_INICIALES; i++) {
                inventario.add(new Casilla(PREFIJO_INICIAL + i));
            }
            inventario.get(0).ocupar(USUARIO_DEMO);
            inventario.get(0).agregarItem(new Item(ITEM_DEMO_NOMBRE, ITEM_DEMO_CANTIDAD));
            persistencia.guardarCasillas(inventario);
        }
        return inventario;
    }

    private void mostrarErrorCritico(RuntimeException ex) {
        DialogoUI.mostrarMensaje(
                null,
                "No se pudo inicializar LocalGestor:\n" + ex.getMessage(),
                "Error Crítico de Inicio",
                JOptionPane.ERROR_MESSAGE
        );
    }
}