package Vista;

import Controlador.AdminController;
import Controlador.AuthController;
import Controlador.UserController;
import Modelo.RolUsuario;
import Modelo.Usuario;

public class AppRouter {
    private final AuthController auth;
    private final AdminController adminCtrl;
    private final UserController userCtrl;

    public AppRouter(AuthController auth, AdminController adminCtrl, UserController userCtrl) {
        if (auth == null || adminCtrl == null || userCtrl == null) {
            throw new IllegalArgumentException("Los controladores de AppRouter no pueden ser nulos.");
        }
        this.auth = auth;
        this.adminCtrl = adminCtrl;
        this.userCtrl = userCtrl;
    }

    public void irAlLogin() {
        new VentanaLogin(this).mostrarVentana();
    }

    public void irAlRegistro() {
        new VentanaRegistro(this).mostrarVentana();
    }

    public void irAlMenuPrincipal() {
        Usuario actual = auth.obtenerUsuarioActualObligatorio();
        if (actual.getRol() == RolUsuario.ADMIN) {
            new MenuDocente(this).mostrarVentana();
        } else {
            new MenuEstudiante(this).mostrarVentana();
        }
    }

    public AuthController getAuth() {
        return auth;
    }

    public AdminController getAdminCtrl() {
        return adminCtrl;
    }

    public UserController getUserCtrl() {
        return userCtrl;
    }
}