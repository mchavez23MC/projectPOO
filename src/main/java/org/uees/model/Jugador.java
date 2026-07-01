package org.uees.model;

public class Jugador {
    private String nombre;
    private int monedas;

    public Jugador() {
    }

    public Jugador(String nombre, int monedas) {
        this.nombre = nombre;
        this.monedas = monedas;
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
