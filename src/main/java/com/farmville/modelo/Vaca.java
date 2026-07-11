package com.farmville.modelo;

/** Animal concreto que produce Leche. */
public class Vaca extends Animal {
    private static final long serialVersionUID = 1L;

    public Vaca() {
        super("Vaca", new Leche());
    }

    @Override
    public Producto product() {
        return new Leche();
    }
}
