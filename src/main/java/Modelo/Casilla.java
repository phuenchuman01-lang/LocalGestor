package Modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Casilla {
    private final String idCasilla;
    private String idUsuarioAsignado;
    private List<Item> items;

    public Casilla(String idCasilla) {
        if (idCasilla == null || idCasilla.isBlank()) {
            throw new IllegalArgumentException("El ID de la casilla no puede ser nulo ni estar vacío.");
        }
        this.idCasilla = idCasilla.trim();
        this.idUsuarioAsignado = "";
        this.items = new ArrayList<>();
    }

    public boolean estaDisponible() {
        return this.idUsuarioAsignado == null || this.idUsuarioAsignado.isBlank();
    }

    public void ocupar(String idUsuario) {
        if (idUsuario == null || idUsuario.isBlank()) {
            throw new IllegalArgumentException("El ID del usuario para ocupar la casilla no puede estar vacío.");
        }
        this.idUsuarioAsignado = idUsuario.trim();
    }

    public void liberar() {
        this.idUsuarioAsignado = "";
    }

    public void vaciarContenido() {
        asegurarItems().clear();
    }

    public String getIdCasilla() {
        return idCasilla;
    }

    public String getIdUsuarioAsignado() {
        return idUsuarioAsignado == null ? "" : idUsuarioAsignado;
    }

    public List<Item> getItems() {
        return Collections.unmodifiableList(asegurarItems());
    }

    public void agregarItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("No se puede agregar un objeto nulo a la casilla " + idCasilla + ".");
        }
        asegurarItems().add(item);
    }

    public boolean removerItem(String idItem) {
        if (idItem == null || idItem.isBlank()) {
            throw new IllegalArgumentException("El ID del objeto a retirar no puede estar vacío.");
        }
        return asegurarItems().removeIf(item -> item.getIdItem().equals(idItem));
    }

    private List<Item> asegurarItems() {
        if (this.items == null) {
            this.items = new ArrayList<>();
        }
        return this.items;
    }
}