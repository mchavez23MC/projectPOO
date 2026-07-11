package com.farmville.modelo;

/** Constantes de balance del juego y fabricas de entidades. */
public final class Catalogo {

    public static final int MONEDAS_INICIALES = 100;
    public static final int COSTO_PARCELA = 20;
    public static final int MAX_PARCELAS = 6;

    private Catalogo() { }

    public static Cultivo crearCultivo(String tipo) {
        switch (tipo) {
            case "Trigo": return new Trigo();
            case "Maiz":  return new Maiz();
            default: throw new IllegalArgumentException("Cultivo desconocido: " + tipo);
        }
    }

    public static Animal crearAnimal(String tipo) {
        switch (tipo) {
            case "Gallina": return new Gallina();
            case "Vaca":    return new Vaca();
            default: throw new IllegalArgumentException("Animal desconocido: " + tipo);
        }
    }
}
