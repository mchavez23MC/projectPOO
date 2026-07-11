package com.farmville.modelo;

/** Animal concreto que produce Huevo. */
public class Gallina extends Animal {
    private static final long serialVersionUID = 1L;

    public Gallina() {
        super("Gallina", new Huevo());
    }

    @Override
    public Producto product() {
        return new Huevo();
    }
}
