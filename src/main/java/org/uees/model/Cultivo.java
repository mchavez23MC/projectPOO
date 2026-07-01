package org.uees.model;

public class Cultivo {
    private String nombre;
    private int diasCosecha;
    private int diasTranscurridos;

    public Cultivo() {
    }

    public Cultivo(String nombre, int diasCosecha, int diasTranscurridos) {
        this.nombre = nombre;
        this.diasCosecha = diasCosecha;
        this.diasTranscurridos = diasTranscurridos;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getDiasCosecha() {
        return diasCosecha;
    }

    public void setDiasCosecha(int diasCosecha) {
        this.diasCosecha = diasCosecha;
    }

    public int getDiasTranscurridos() {
        return diasTranscurridos;
    }

    public void setDiasTranscurridos(int diasTranscurridos) {
        this.diasTranscurridos = diasTranscurridos;
    }
}
