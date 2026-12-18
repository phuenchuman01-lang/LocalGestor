package Modelo;

import java.util.ArrayList;
import java.util.List;

public class Casilla {
    private final String idCasilla;
    private String idUsuarioAsignado;
    private List<Item> items;

    public Casilla(String idCasilla) {
        this.idCasilla = idCasilla;
        this.idUsuarioAsignado = null;
        this.items = new ArrayList<>();
    }

    public boolean estaDisponible() {
        return this.idUsuarioAsignado == null || this.idUsuarioAsignado.isBlank();
    }

    public void ocupar(String idUsuario) {
        this.idUsuarioAsignado = idUsuario;
    }

    public void liberar() {
        this.idUsuarioAsignado = null;
    }

    public void vaciarContenido() {
        asegurarItems().clear();
    }

    public String getIdCasilla() { return idCasilla; }
    public String getIdUsuarioAsignado() { return idUsuarioAsignado; }
    public void setIdUsuarioAsignado(String idUsuarioAsignado) { this.idUsuarioAsignado = idUsuarioAsignado; }
    public List<Item> getItems() { return asegurarItems(); }

    public void agregarItem(Item item) { asegurarItems().add(item); }

    public boolean removerItem(String idItem) {
        return asegurarItems().removeIf(item -> item.getIdItem().equals(idItem));
    }

    private List<Item> asegurarItems() {
        if (this.items == null) {
            this.items = new ArrayList<>();
        }
        return this.items;
    }
}