package org.uees.model;

import java.io.Serializable;

public class Parcela implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private int precio;
    private Cultivo cultivo;

    public Parcela() {
    }

    public Parcela(String id, int precio) {
        this.id = id;
        this.precio = precio;
        this.cultivo = null;
    }


    public boolean tieneCultivo(){
        return this.cultivo != null;
    }

    public Cultivo cosechar() {
        if (this.tieneCultivo()){
            Cultivo cosecha = this.cultivo;
            this.cultivo = null;
            return cosecha;
        }
        //IMPLEMENTAR UNA EXCEPCION CUSTOM
        return null;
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
