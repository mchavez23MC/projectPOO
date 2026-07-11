package com.farmville.modelo;

import java.io.Serializable;

/**
 * Clase abstracta: animal de la granja.
 * 'tieneProducto' es una extension minima al UML para reflejar en la GUI
 * cuando el animal ya genero un producto listo para recolectar.
 */
public abstract class Animal implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private Producto producto;   // tipo de producto que genera (composicion)
    private boolean alimentado;
    private boolean tieneProducto;

    protected Animal(String nombre, Producto producto) {
        this.nombre = nombre;
        this.producto = producto;
        this.alimentado = false;
        this.tieneProducto = false;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    /** Alimenta al animal: requisito para que produzca al avanzar el dia. */
    public void alimentar() {
        this.alimentado = true;
    }

    public boolean estaAlimentado() {
        return alimentado;
    }

    public boolean tieneProducto() {
        return tieneProducto;
    }

    /** Al pasar el dia, un animal alimentado genera su producto. */
    public void generarProducto() {
        if (alimentado) {
            tieneProducto = true;
        }
    }

    /**
     * Recolecta el producto listo, reiniciando el estado del animal.
     * @return el producto generado (polimorfismo via product()).
     */
    public Producto recolectar() {
        Producto p = product();
        tieneProducto = false;
        alimentado = false;
        return p;
    }

    /** Fabrica el producto concreto. Implementado por cada subclase. */
    public abstract Producto product();
}
