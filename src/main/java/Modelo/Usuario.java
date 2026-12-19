package Modelo;

public class Usuario {
    private final String idUsuario;
    private String nombre;
    private String password;
    private final RolUsuario rol;

    public Usuario(String idUsuario, String nombre, String password, RolUsuario rol) {
        if (idUsuario == null || idUsuario.isBlank()) {
            throw new IllegalArgumentException("El ID de usuario no puede ser nulo ni estar vacío.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede ser nulo ni estar vacío.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("La contraseña no puede ser nula ni estar vacía.");
        }
        if (rol == null) {
            throw new IllegalArgumentException("El rol de usuario no puede ser nulo.");
        }
        this.idUsuario = idUsuario.trim();
        this.nombre = nombre.trim();
        this.password = password;
        this.rol = rol;
    }

    public boolean validarCredenciales(String id, String pass) {
        if (id == null || pass == null) {
            return false;
        }
        return this.idUsuario.equalsIgnoreCase(id.trim()) && this.password.equals(pass);
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede ser nulo ni estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("La contraseña no puede ser nula ni estar vacía.");
        }
        this.password = password;
    }

    public RolUsuario getRol() {
        return rol;
    }
}