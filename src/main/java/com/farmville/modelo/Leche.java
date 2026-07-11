package com.farmville.modelo;

/** Producto concreto de la Vaca. */
public class Leche extends Producto {
    private static final long serialVersionUID = 1L;

    public Leche() {
        super("Leche", 18);
    }

    @Override
    public int vender() {
        return (int) getPrecio();
    }
}
