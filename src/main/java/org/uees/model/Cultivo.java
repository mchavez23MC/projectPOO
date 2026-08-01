package org.uees.model;

import java.io.Serializable;

public class Cultivo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private int diasCosecha;
    private int diasTranscurridos;
    private int precio;

    public Cultivo() {
    }

    public Cultivo(String nombre, int diasCosecha, int diasTranscurridos, int precio) {
        this.nombre = nombre;
        this.diasCosecha = diasCosecha;
        this.diasTranscurridos = diasTranscurridos;
        this.precio = precio;
    }

    public boolean checkCosechar(){
        return this.getDiasTranscurridos() >= this.getDiasCosecha();
    }

    public void avanzarDias(int dias){
        if(dias > 0){
            this.diasTranscurridos += dias;
        }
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

    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        this.precio = precio;
    }
}
