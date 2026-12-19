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
        if (rutaArchivo == null || rutaArchivo.isBlank()) {
            throw new IllegalArgumentException("La ruta del archivo JSON no puede ser nula ni vacía.");
        }
        if (tipoArreglo == null) {
            throw new IllegalArgumentException("El tipo de arreglo para deserialización no puede ser nulo.");
        }
        this.rutaArchivo = Paths.get(rutaArchivo);
        this.tipoArreglo = tipoArreglo;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    @Override
    public void guardarTodos(List<T> entidades) {
        if (entidades == null) {
            throw new IllegalArgumentException("La lista de entidades a guardar no puede ser nula.");
        }
        try {
            if (rutaArchivo.getParent() != null) {
                Files.createDirectories(rutaArchivo.getParent());
            }
            try (Writer writer = Files.newBufferedWriter(rutaArchivo, StandardCharsets.UTF_8)) {
                gson.toJson(entidades, writer);
            }
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Error de escritura al guardar el archivo JSON en la ruta: " + rutaArchivo.toAbsolutePath(), e
            );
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
            throw new IllegalStateException(
                    "El archivo JSON está corrupto o mal formado en la ruta: " + rutaArchivo.toAbsolutePath(), e
            );
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Error de lectura al cargar el archivo JSON desde la ruta: " + rutaArchivo.toAbsolutePath(), e
            );
        }
    }
}