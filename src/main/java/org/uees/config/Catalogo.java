package org.uees.config;

/**
 * Constantes de balance del juego que no pertenecen a un tipo concreto.
 *
 * <p>Clase de utilidad: no se instancia.</p>
 */
public final class Catalogo {

    /** Monedas con las que arranca el jugador. */
    public static final int MONEDAS_INICIALES = 100;

    /** Precio de una parcela en el mercado. */
    public static final int COSTO_PARCELA = 40;

    /** Tope de parcelas que caben en una granja. */
    public static final int MAX_PARCELAS = 6;

    /** Tope de animales que caben en el corral. */
    public static final int MAX_ANIMALES = 6;

    /** Maximo de dias que se pueden avanzar de una sola vez. */
    public static final int MAX_DIAS_AVANCE = 6;

    /** Archivo donde se guarda la partida. */
    public static final String ARCHIVO_PARTIDA = "partida.dat";

    private Catalogo() {
        // Clase de utilidad.
    }
}
