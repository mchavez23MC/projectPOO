package org.uees.model;

/** Produce {@link Leche}. */
public class Vaca extends Animal {
    private static final long serialVersionUID = 1L;

    private int precioProducto;

    public Vaca() {
    }

    public Vaca(String nombre, int precioProducto, boolean alimentado) {
        super(nombre, null, alimentado);
        this.precioProducto = precioProducto;
        this.producto = producir();
    }

    @Override
    public Producto producir() {
        return new Leche(precioProducto);
    }

    @Override
    public String getSprite() {
        return "vaca";
    }

    @Override
    public String sonido() {
        return "Muge agradecida.";
    }
}
