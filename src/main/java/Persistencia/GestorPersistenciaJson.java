package Persistencia;

import Modelo.Casilla;
import Modelo.Usuario;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class GestorPersistenciaJson {
    public static final String RUTA_REGISTRO_USUARIOS = "datos/Registro Usuarios.json";
    public static final String RUTA_REGISTRO_CASILLEROS = "datos/Registro casillero.json";

    private final Repositorio<Usuario> repositorioUsuarios;
    private final Repositorio<Casilla> repositorioCasillas;

    public GestorPersistenciaJson() {
        this(
                new RepositorioJson<>(RUTA_REGISTRO_USUARIOS, Usuario[].class),
                new RepositorioJson<>(RUTA_REGISTRO_CASILLEROS, Casilla[].class)
        );
    }

    public GestorPersistenciaJson(Repositorio<Usuario> repositorioUsuarios, Repositorio<Casilla> repositorioCasillas) {
        if (repositorioUsuarios == null || repositorioCasillas == null) {
            throw new IllegalArgumentException("Los repositorios de persistencia no pueden ser nulos.");
        }
        this.repositorioUsuarios = repositorioUsuarios;
        this.repositorioCasillas = repositorioCasillas;
    }

    public List<Usuario> cargarUsuarios() {
        return repositorioUsuarios.cargarTodos();
    }

    public void guardarUsuarios(Collection<Usuario> usuarios) {
        if (usuarios == null) {
            throw new IllegalArgumentException("La colección de usuarios a guardar no puede ser nula.");
        }
        repositorioUsuarios.guardarTodos(new ArrayList<>(usuarios));
    }

    public List<Casilla> cargarCasillas() {
        return repositorioCasillas.cargarTodos();
    }

    public void guardarCasillas(List<Casilla> casillas) {
        if (casillas == null) {
            throw new IllegalArgumentException("La lista de casillas a guardar no puede ser nula.");
        }
        repositorioCasillas.guardarTodos(casillas);
    }
}