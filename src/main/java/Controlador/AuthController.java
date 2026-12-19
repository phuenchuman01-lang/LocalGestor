package Controlador;

import Modelo.RolUsuario;
import Modelo.Usuario;
import Persistencia.GestorPersistenciaJson;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class AuthController {
    private final Map<String, Usuario> usuarios;
    private final GestorPersistenciaJson persistencia;
    private Usuario usuarioActual;

    public AuthController(GestorPersistenciaJson persistencia) {
        if (persistencia == null) {
            throw new IllegalArgumentException("El gestor de persistencia no puede ser nulo.");
        }
        this.persistencia = persistencia;
        this.usuarios = new HashMap<>();
        cargarUsuariosIniciales();
    }

    private void cargarUsuariosIniciales() {
        List<Usuario> usuariosGuardados = persistencia.cargarUsuarios();
        boolean requiereGuardado = false;

        for (Usuario u : usuariosGuardados) {
            if (u != null && u.getIdUsuario() != null && !u.getIdUsuario().isBlank()) {
                usuarios.put(normalizarClave(u.getIdUsuario()), u);
            }
        }

        if (usuarios.isEmpty()) {
            usuarios.put(
                    normalizarClave("admin"),
                    new Usuario("admin", "Administrador Principal", "admin123", RolUsuario.ADMIN)
            );
            usuarios.put(
                    normalizarClave("user01"),
                    new Usuario("user01", "Estudiante Prueba", "1234", RolUsuario.USUARIO)
            );
            requiereGuardado = true;
        } else if (!existeUsuario("admin")) {
            usuarios.put(
                    normalizarClave("admin"),
                    new Usuario("admin", "Administrador Principal", "admin123", RolUsuario.ADMIN)
            );
            requiereGuardado = true;
        }

        if (requiereGuardado) {
            persistencia.guardarUsuarios(usuarios.values());
        }
    }

    public boolean iniciarSesion(String idUsuario, String password) {
        if (idUsuario == null || idUsuario.isBlank() || password == null || password.isBlank()) {
            return false;
        }
        Usuario usuario = usuarios.get(normalizarClave(idUsuario));
        if (usuario != null && usuario.validarCredenciales(idUsuario, password)) {
            this.usuarioActual = usuario;
            return true;
        }
        return false;
    }

    public void cerrarSesion() {
        this.usuarioActual = null;
    }

    public Optional<Usuario> getUsuarioActual() {
        return Optional.ofNullable(usuarioActual);
    }

    public Usuario obtenerUsuarioActualObligatorio() {
        return getUsuarioActual()
                .orElseThrow(() -> new IllegalStateException("No existe una sesión de usuario activa."));
    }

    public boolean existeUsuario(String idUsuario) {
        if (idUsuario == null || idUsuario.isBlank()) {
            return false;
        }
        return usuarios.containsKey(normalizarClave(idUsuario));
    }

    public Optional<Usuario> obtenerUsuarioPorId(String idUsuario) {
        if (idUsuario == null || idUsuario.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(usuarios.get(normalizarClave(idUsuario)));
    }

    public void registrarUsuario(String id, String nombre, String password, RolUsuario rol) {
        if (id == null || id.isBlank() || nombre == null || nombre.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Todos los campos son obligatorios.");
        }
        if (rol == null) {
            throw new IllegalArgumentException("Debe especificar un rol válido.");
        }

        String clave = normalizarClave(id);
        if (usuarios.containsKey(clave)) {
            throw new IllegalArgumentException("El usuario '" + id.trim() + "' ya existe en el sistema.");
        }

        Usuario nuevoUsuario = new Usuario(id.trim(), nombre.trim(), password, rol);
        usuarios.put(clave, nuevoUsuario);
        persistencia.guardarUsuarios(usuarios.values());
    }

    private String normalizarClave(String idUsuario) {
        return idUsuario.trim().toLowerCase(Locale.ROOT);
    }
}