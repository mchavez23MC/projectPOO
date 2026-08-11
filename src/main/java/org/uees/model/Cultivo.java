package org.uees.model;

import java.io.Serializable;

/**
 * Cultivo sembrado en una {@link Parcela}.
 *
 * <p>El estado y el ciclo de crecimiento ({@link #checkCosechar()},
 * {@link #avanzarDias(int)}) son comunes a todo cultivo; lo que cambia
 * segun el tipo es como se calcula la ganancia al cosechar y que sprite
 * usa, asi que esos dos quedan abstractos.</p>
 */
public abstract class Cultivo implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String nombre;
    protected int diasCosecha;
    protected int diasTranscurridos;
    protected int precio;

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

    /** Ganancia al cosechar este cultivo; cada subclase decide como se calcula. */
    public abstract int calcularGanancia();

    /** Nombre del sprite a usar para dibujar este cultivo. */
    public abstract String getSprite();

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
