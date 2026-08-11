package org.uees.model;

import java.io.Serializable;

/**
 * Producto que genera un {@link Animal} al ser recolectado.
 *
 * <p>Concentra el nombre y el precio base; cada subclase decide como se
 * calcula el precio de venta final via {@link #getPrecioVenta()}.</p>
 */
public abstract class Producto implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String nombre;
    protected int precioBase;

    public Producto() {
    }

    public Producto(String nombre, int precioBase) {
        this.nombre = nombre;
        this.precioBase = precioBase;
    }

    /** Precio al que se vende este producto en el pueblo. */
    public abstract int getPrecioVenta();

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(int precioBase) {
        this.precioBase = precioBase;
    }
}
