package Persistencia;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class RepositorioJson<T> implements Repositorio<T> {
    private final Path rutaArchivo;
    private final Class<T[]> tipoArreglo;
    private final Gson gson;

    public RepositorioJson(String rutaArchivo, Class<T[]> tipoArreglo) {
        this.rutaArchivo = Paths.get(rutaArchivo);
        this.tipoArreglo = tipoArreglo;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    @Override
    public void guardarTodos(List<T> entidades) {
    }

    @Override
    public List<T> cargarTodos() {
        return new ArrayList<>();
    }
}