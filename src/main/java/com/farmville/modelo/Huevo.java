package com.farmville.modelo;

/** Producto concreto de la Gallina. */
public class Huevo extends Producto {
    private static final long serialVersionUID = 1L;

    public Huevo() {
        super("Huevo", 10);
    }

    @Override
    public int vender() {
        return (int) getPrecio();
    }
}
