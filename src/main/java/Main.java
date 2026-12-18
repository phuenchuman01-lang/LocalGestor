import Controlador.AdminController;
import Controlador.AuthController;
import Controlador.GuardiaCasilla;
import Controlador.UserController;
import Modelo.Casilla;
import Modelo.Item;
import Modelo.RegistroHistorial;
import Persistencia.GestorPersistenciaJson;
import Vista.AppRouter;
import Vista.DialogoUI;
import Vista.TemaUI;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TemaUI.aplicarTemaGlobal();
            try {
                // 1. Capa de persistencia JSON (puente con Registro Usuarios.json y Registro casillero.json)
                GestorPersistenciaJson persistencia = new GestorPersistenciaJson();

                // 2. Autenticación (carga usuarios o siembra admin y user01 si es primera ejecución)
                AuthController auth = new AuthController(persistencia);

                // 3. Inventario de casillas (carga desde JSON o siembra módulo inicial)
                List<Casilla> inventario = persistencia.cargarCasillas();
                if (inventario.isEmpty()) {
                    for (int i = 1; i <= 10; i++) {
                        inventario.add(new Casilla("LAB-" + i));
                    }
                    inventario.get(0).ocupar("user01");
                    inventario.get(0).agregarItem(new Item("Microscopio Óptico", 1));
                    persistencia.guardarCasillas(inventario);
                }

                List<RegistroHistorial> auditoria = new ArrayList<>();

                // 4. Validaciones cruzadas y búsqueda normalizada
                GuardiaCasilla guardia = new GuardiaCasilla(auth, inventario);

                // 5. Controladores conectados a GuardiaCasilla y GestorPersistenciaJson
                AdminController adminCtrl = new AdminController(inventario, auditoria, guardia, persistencia);
                UserController userCtrl = new UserController(inventario, auditoria, guardia, persistencia);

                // 6. Router y arranque de interfaz
                AppRouter router = new AppRouter(auth, adminCtrl, userCtrl);
                router.irAlLogin();
            } catch (RuntimeException ex) {
                DialogoUI.mostrarMensaje(
                        null,
                        "No se pudo inicializar LocalGestor:\n" + ex.getMessage(),
                        "Error Crítico de Inicio",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}