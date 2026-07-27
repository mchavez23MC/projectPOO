package org.uees.config;

import org.uees.model.Cultivo;

/**
 * Tipos de cultivo disponibles y su balance de juego.
 *
 * <p>Existe porque el modelo de {@code org.uees} no tiene subclases de
 * {@link Cultivo}: un cultivo se distingue solo por su nombre. Este enum
 * concentra esos datos en un unico lugar, en vez de repartir constantes
 * y comparaciones de texto por el controlador.</p>
 */
public enum TipoCultivo {

    TRIGO("Trigo", 2, 15, 5),
    MAIZ("Maiz", 3, 25, 8);

    private final String nombre;
    private final int diasCosecha;
    private final int ganancia;
    private final int costoSemilla;

    TipoCultivo(String nombre, int diasCosecha, int ganancia, int costoSemilla) {
        this.nombre = nombre;
        this.diasCosecha = diasCosecha;
        this.ganancia = ganancia;
        this.costoSemilla = costoSemilla;
    }

    public String getNombre() {
        return nombre;
    }

    public int getDiasCosecha() {
        return diasCosecha;
    }

    public int getGanancia() {
        return ganancia;
    }

    public int getCostoSemilla() {
        return costoSemilla;
    }

    /** Crea un cultivo recien sembrado, con cero dias transcurridos. */
    public Cultivo crear() {
        return new Cultivo(nombre, diasCosecha, 0, ganancia);
    }
}
