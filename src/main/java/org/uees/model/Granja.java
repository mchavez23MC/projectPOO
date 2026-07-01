package org.uees.model;

import java.util.List;

public class Granja {
    private String nombre;
    private List<Parcela> parcelas;
    private List<Animal> animales;
    private Jugador jugador;
    private List<Cultivo> cultivos;

    public Granja(String nombre, List<Parcela> parcelas, List<Animal> animales, Jugador jugador, List<Cultivo> cultivos) {
        this.nombre = nombre;
        this.parcelas = parcelas;
        this.animales = animales;
        this.jugador = jugador;
        this.cultivos = cultivos;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<Parcela> getParcelas() {
        return parcelas;
    }

    public void setParcela(Parcela parcela) {
        this.parcelas.add(parcela);
    }

    public List<Animal> getAnimales() {
        return animales;
    }

    public void setAnimale(Animal animal) {
        this.animales.add(animal);
    }

    public Jugador getJugador() {
        return jugador;
    }

    public void setJugador(Jugador jugador) {
        this.jugador = jugador;
    }

    public List<Cultivo> getCultivos() {
        return cultivos;
    }

    public void setCultivo(Cultivo cultivo) {
        this.cultivos.add(cultivo);
    }
}
