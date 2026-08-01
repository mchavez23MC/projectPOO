package org.uees.model;

import java.io.Serializable;

public class Jugador implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private int monedas;

    public Jugador() {
    }

    public Jugador(String nombre, int monedas) {
        this.nombre = nombre;
        this.monedas = monedas;
    }

    public void agregarMonedas(int cantidad){
        if (cantidad > 0){
            this.monedas += cantidad;
        }
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getMonedas() {
        return monedas;
    }

    public void setMonedas(int monedas) {
        this.monedas = monedas;
    }
}
