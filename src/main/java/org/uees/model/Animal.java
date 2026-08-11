package org.uees.model;

import java.io.Serializable;

/**
 * Animal del corral.
 *
 * <p>El estado (nombre, alimentado, producto actual) y el ciclo de
 * recoleccion son comunes a todo animal; {@link #recolectar()} es un
 * Template Method que valida que el animal este alimentado, entrega el
 * producto listo y usa {@link #producir()} (abstracto) para dejar el
 * siguiente producto en camino. Cada subclase solo aporta que producto
 * genera, su sprite y su sonido.</p>
 */
public abstract class Animal implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String nombre;
    protected Producto producto;
    protected boolean alimentado;

    public Animal() {
    }

    public Animal(String nombre, Producto producto, boolean alimentado) {
        this.nombre = nombre;
        this.producto = producto;
        this.alimentado = alimentado;
    }

    /** Marca al animal como alimentado, dejando su producto listo para recolectar. */
    public void alimentar() {
        this.alimentado = true;
    }

    public boolean puedeProducir() {
        return alimentado && producto != null;
    }

    /**
     * Template Method: valida que el animal este alimentado, devuelve el
     * producto listo y deja al animal hambriento con el siguiente producto
     * en camino (generado via {@link #producir()}).
     *
     * @return el producto recolectado, o {@code null} si el animal no tenia nada listo.
     */
    public Producto recolectar() {
        if (!puedeProducir()) {
            return null;
        }
        Producto listo = this.producto;
        this.producto = producir();
        this.alimentado = false;
        return listo;
    }

    /** Crea el siguiente producto que este animal generara. */
    public abstract Producto producir();

    /** Nombre del sprite a usar para dibujar este animal. */
    public abstract String getSprite();

    /** Sonido que hace el animal al ser alimentado. */
    public abstract String sonido();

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

    public boolean isAlimentado() {
        return alimentado;
    }

    public void setAlimentado(boolean alimentado) {
        this.alimentado = alimentado;
    }
}
