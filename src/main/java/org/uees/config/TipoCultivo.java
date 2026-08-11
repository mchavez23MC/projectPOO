package org.uees.config;

import org.uees.model.Cultivo;
import org.uees.model.Maiz;
import org.uees.model.Trigo;

/**
 * Tipos de cultivo disponibles y su balance de juego.
 *
 * <p>Sigue existiendo aun con {@link Cultivo} como jerarquia de subclases:
 * es el catalogo de balance del juego y una fabrica (Factory Method) que
 * arma el menu del mercado con {@code values()} sin que la vista o el
 * controlador conozcan las clases concretas ({@link Trigo}, {@link Maiz}).</p>
 */
public enum TipoCultivo {

    TRIGO("Trigo", 2, 15, 5) {
        @Override
        public Cultivo crear() {
            return new Trigo(getDiasCosecha(), 0, getGanancia());
        }
    },
    MAIZ("Maiz", 3, 25, 8) {
        @Override
        public Cultivo crear() {
            return new Maiz(getDiasCosecha(), 0, getGanancia());
        }
    };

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
    public abstract Cultivo crear();
}
