package org.uees.model;

import org.uees.tiempo.Tiempo;

import java.io.Serializable;
import java.util.Map;

public class Granja implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private Jugador jugador;
    private Map<String, Parcela> parcelas;
    private Map<String, Animal> animales;
    private Tiempo tiempo;

    public Granja() {
    }


    public Granja(String nombre, Jugador jugador, Map<String, Parcela> parcelas, Map<String, Animal> animales, Tiempo tiempo) {
        this.nombre = nombre;
        this.jugador = jugador;
        this.parcelas = parcelas;
        this.animales = animales;
        this.tiempo = tiempo;
    }

    public void agregarAnimal(Animal animal){
        animales.put(animal.getNombre(), animal);
    }

    public void agregarParcela(Parcela parcela){
        parcelas.put(parcela.getId(), parcela);
    }

    public Tiempo getTiempo() {
        return tiempo;
    }

    public void setTiempo(Tiempo tiempo) {
        this.tiempo = tiempo;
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

    @Override
    public String toString() {
        return "Granja{" +
                "nombre='" + nombre + '\'' +
                ", parcelas=" + parcelas +
                ", animales=" + animales +
                ", jugador=" + jugador +
                '}';
    }
}
