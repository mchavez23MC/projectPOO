package com.farmville.modelo;

import java.io.Serializable;
import com.farmville.servicios.CultivoService;

/**
 * Clase abstracta: cultivo sembrado en una parcela.
 * Implementa CultivoService (ciclo de crecimiento).
 * 'costo' es el precio de la semilla (extension al UML para la logica de siembra).
 */
public abstract class Cultivo implements CultivoService, Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private int diasCosecha;
    private int diasTranscurridos;
    private double precio;   // ganancia al cosechar
    private int costo;       // costo de la semilla al sembrar

    protected Cultivo(String nombre, int diasCosecha, double precio, int costo) {
        this.nombre = nombre;
        this.diasCosecha = diasCosecha;
        this.diasTranscurridos = 0;
        this.precio = precio;
        this.costo = costo;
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

    public void setDiasTranscurridos(int dias) {
        this.diasTranscurridos = dias;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getCosto() {
        return costo;
    }

    @Override
    public void avanzarDia() {
        if (diasTranscurridos < diasCosecha) {
            diasTranscurridos++;
        }
    }

    @Override
    public boolean checkCosechar() {
        return diasTranscurridos >= diasCosecha;
    }

    /** Devuelve las monedas de ganancia al cosechar. Polimorfismo. */
    public abstract int cosechar();
}
