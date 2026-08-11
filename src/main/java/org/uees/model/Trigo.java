package org.uees.model;

/** El trigo madura rapido y siempre paga su precio base, sin importar cuanto se deje en la tierra. */
public class Trigo extends Cultivo {
    private static final long serialVersionUID = 1L;

    public Trigo() {
    }

    public Trigo(int diasCosecha, int diasTranscurridos, int precio) {
        super("Trigo", diasCosecha, diasTranscurridos, precio);
    }

    @Override
    public int calcularGanancia() {
        return precio;
    }

    @Override
    public String getSprite() {
        return "trigo";
    }
}
