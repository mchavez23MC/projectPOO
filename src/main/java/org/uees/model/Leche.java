package org.uees.model;

/** Producto que genera la {@link Vaca}. */
public class Leche extends Producto {
    private static final long serialVersionUID = 1L;

    public Leche() {
    }

    public Leche(int precioBase) {
        super("Leche", precioBase);
    }

    @Override
    public int getPrecioVenta() {
        return precioBase;
    }
}
