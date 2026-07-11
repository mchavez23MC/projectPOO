package com.farmville.modelo;

/** Cultivo concreto: Maiz (costo 8, ganancia 22, 3 dias). */
public class Maiz extends Cultivo {
    private static final long serialVersionUID = 1L;

    public Maiz() {
        super("Maiz", 3, 22, 8);
    }

    @Override
    public int cosechar() {
        return (int) getPrecio();
    }
}
