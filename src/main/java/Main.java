import Controlador.AdminController;
import Controlador.AuthController;
import Controlador.GuardiaCasilla;
import Controlador.UserController;
import Modelo.Casilla;
import Modelo.Item;
import Modelo.RegistroHistorial;
import Modelo.RolUsuario;
import Persistencia.GestorPersistenciaJson;
import Vista.AppRouter;
import Vista.DialogoUI;
import Vista.TemaUI;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TemaUI.aplicarTemaGlobal();
            try {
                GestorPersistenciaJson persistencia = new GestorPersistenciaJson();
                AuthController auth = new AuthController(persistencia);

                List<Casilla> inventario = persistencia.cargarCasillas();
                if (inventario.isEmpty()) {
                    if (!auth.existeUsuario("user01")) {
                        auth.registrarUsuario("user01", "Estudiante Prueba", "1234", RolUsuario.USUARIO);
                    }
                    for (int i = 1; i <= 10; i++) {
                        inventario.add(new Casilla("LAB-" + i));
                    }
                    inventario.get(0).ocupar("user01");
                    inventario.get(0).agregarItem(new Item("Microscopio Óptico", 1));
                    persistencia.guardarCasillas(inventario);
                }

                List<RegistroHistorial> auditoria = new ArrayList<>();
                GuardiaCasilla guardia = new GuardiaCasilla(auth, inventario);
                AdminController adminCtrl = new AdminController(inventario, auditoria, guardia, persistencia);
                UserController userCtrl = new UserController(inventario, auditoria, guardia, persistencia);

                System.out.println("Usuarios JSON: " + Paths.get(GestorPersistenciaJson.RUTA_REGISTRO_USUARIOS).toAbsolutePath());
                System.out.println("Casillas JSON: " + Paths.get(GestorPersistenciaJson.RUTA_REGISTRO_CASILLEROS).toAbsolutePath());
                System.out.println("Admin cargado: " + auth.existeUsuario("admin") + " | user01 cargado: " + auth.existeUsuario("user01"));
                System.out.println("Casillas cargadas: " + inventario.size());

                AppRouter router = new AppRouter(auth, adminCtrl, userCtrl);
                router.irAlLogin();
            } catch (RuntimeException ex) {
                ex.printStackTrace();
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