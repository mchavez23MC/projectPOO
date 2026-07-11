package com.farmville.modelo;

import java.io.Serializable;

/**
 * Clase abstracta: producto generado por un animal.
 * Encapsulamiento (atributos privados) + abstraccion (vender()).
 */
public abstract class Producto implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private double precioVenta;

    protected Producto(String nombre, double precioVenta) {
        this.nombre = nombre;
        this.precioVenta = precioVenta;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precioVenta;
    }

    public void setPrecio(double precio) {
        this.precioVenta = precio;
    }

    /** Devuelve las monedas obtenidas al venderse. Polimorfismo. */
    public abstract int vender();
}
