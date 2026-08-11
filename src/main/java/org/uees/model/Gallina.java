package org.uees.model;

/** Produce {@link Huevo}. */
public class Gallina extends Animal {
    private static final long serialVersionUID = 1L;

    private int precioProducto;

    public Gallina() {
    }

    public Gallina(String nombre, int precioProducto, boolean alimentado) {
        super(nombre, null, alimentado);
        this.precioProducto = precioProducto;
        this.producto = producir();
    }

    @Override
    public Producto producir() {
        return new Huevo(precioProducto);
    }

    @Override
    public String getSprite() {
        return "gallina";
    }

    @Override
    public String sonido() {
        return "Cacarea contenta.";
    }
}
