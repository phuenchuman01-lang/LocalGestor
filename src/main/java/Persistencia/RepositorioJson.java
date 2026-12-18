package Persistencia;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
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
        try {
            if (rutaArchivo.getParent() != null) {
                Files.createDirectories(rutaArchivo.getParent());
            }
            try (Writer writer = Files.newBufferedWriter(rutaArchivo, StandardCharsets.UTF_8)) {
                gson.toJson(entidades, writer);
            }
        } catch (IOException e) {
            throw new RuntimeException("No se pudo guardar el archivo: " + rutaArchivo, e);
        }
    }

    @Override
    public List<T> cargarTodos() {
        if (Files.notExists(rutaArchivo)) {
            return new ArrayList<>();
        }
        try (Reader reader = Files.newBufferedReader(rutaArchivo, StandardCharsets.UTF_8)) {
            T[] arreglo = gson.fromJson(reader, tipoArreglo);
            return arreglo == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(arreglo));
        } catch (JsonParseException e) {
            throw new RuntimeException("El archivo JSON está dañado: " + rutaArchivo, e);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo leer el archivo: " + rutaArchivo, e);
        }
    }
}