package com.farmville.modelo;

import java.io.Serializable;

/**
 * Controla el paso de los dias dentro del juego.
 * Es un atributo de Granja (composicion).
 */
public class Tiempo implements Serializable {
    private static final long serialVersionUID = 1L;

    private int dias;

    public Tiempo() {
        this.dias = 1;
    }

    /** Incrementa el contador de dias en uno. */
    public void adelantarTiempo() {
        dias++;
    }

    public int getDias() {
        return dias;
    }

    /** Reinicia el contador (nueva partida). */
    public void reiniciar() {
        dias = 1;
    }
}
