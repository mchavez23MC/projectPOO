package org.uees.model;

public class Parcela {
    private String id;
    private int precio;
    private Cultivo cultivo;

    public Parcela() {
    }

    public Parcela(String id, int precio, Cultivo cultivo) {
        this.id = id;
        this.precio = precio;
        this.cultivo = cultivo;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        this.precio = precio;
    }

    public Cultivo getCultivo() {
        return cultivo;
    }

    public void setCultivo(Cultivo cultivo) {
        this.cultivo = cultivo;
    }
}
