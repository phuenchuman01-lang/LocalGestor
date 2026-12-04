package Persistencia;

import java.util.List;

public interface Repositorio<T> {
    void guardarTodos(List<T> entidades);
    List<T> cargarTodos();
}