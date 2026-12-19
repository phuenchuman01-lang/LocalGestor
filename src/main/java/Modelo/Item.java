package Modelo;

import java.util.UUID;

public class Item {
    private final String idItem;
    private String nombre;
    private int cantidad;

    public Item(String nombre, int cantidad) {
        this(UUID.randomUUID().toString(), nombre, cantidad);
    }

    public Item(String idItem, String nombre, int cantidad) {
        if (idItem == null || idItem.isBlank()) {
            throw new IllegalArgumentException("El ID del item no puede ser nulo ni estar vacío.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del objeto no puede ser nulo ni estar vacío.");
        }
        this.idItem = idItem.trim();
        this.nombre = nombre.trim();
        setCantidad(cantidad);
    }

    public String getIdItem() {
        return idItem;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del objeto no puede ser nulo ni estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = Math.max(0, cantidad);
    }

    @Override
    public String toString() {
        return String.format("%s (Cant: %d) [ID: %s]", nombre, cantidad, idItem.substring(0, Math.min(6, idItem.length())));
    }
}