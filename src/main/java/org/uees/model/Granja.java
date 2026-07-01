package org.uees.model;

import java.util.Map;

public class Granja {
    private String nombre;
    private Map<String, Parcela> parcelas;
    private Map<String, Animal> animales;
    private Jugador jugador;

    public Granja(String nombre, Map<String, Parcela> parcelas, Map<String, Animal> animales, Jugador jugador) {
        this.nombre = nombre;
        this.parcelas = parcelas;
        this.animales = animales;
        this.jugador = jugador;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Map<String, Parcela> getParcelas() {
        return parcelas;
    }

    public void setParcelas(Map<String, Parcela> parcelas) {
        this.parcelas = parcelas;
    }

    public Map<String, Animal> getAnimales() {
        return animales;
    }

    public void setAnimales(Map<String, Animal> animales) {
        this.animales = animales;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public void setJugador(Jugador jugador) {
        this.jugador = jugador;
    }
}
