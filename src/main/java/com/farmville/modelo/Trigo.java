package com.farmville.modelo;

/** Cultivo concreto: Trigo (costo 5, ganancia 15, 2 dias). */
public class Trigo extends Cultivo {
    private static final long serialVersionUID = 1L;

    public Trigo() {
        super("Trigo", 2, 15, 5);
    }

    @Override
    public int cosechar() {
        return (int) getPrecio();
    }
}
