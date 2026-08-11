package org.uees.model;

/** Producto que genera la {@link Gallina}. */
public class Huevo extends Producto {
    private static final long serialVersionUID = 1L;

    public Huevo() {
    }

    public Huevo(int precioBase) {
        super("Huevo", precioBase);
    }

    @Override
    public int getPrecioVenta() {
        return precioBase;
    }
}
