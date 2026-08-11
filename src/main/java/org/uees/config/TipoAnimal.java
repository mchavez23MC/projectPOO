package org.uees.config;

import org.uees.model.Animal;
import org.uees.model.Gallina;
import org.uees.model.Vaca;

/**
 * Tipos de animal disponibles, su precio y el producto que generan.
 *
 * <p>Sigue existiendo aun con {@link Animal} como jerarquia de subclases:
 * es el catalogo de balance del juego y una fabrica (Factory Method) que
 * arma el menu del mercado con {@code values()} sin que la vista o el
 * controlador conozcan las clases concretas ({@link Gallina}, {@link Vaca}).</p>
 */
public enum TipoAnimal {

    GALLINA("Gallina", 15, 8) {
        @Override
        public Animal crear(int numero) {
            return new Gallina(getNombre() + " " + numero, getPrecioProducto(), false);
        }
    },
    VACA("Vaca", 35, 14) {
        @Override
        public Animal crear(int numero) {
            return new Vaca(getNombre() + " " + numero, getPrecioProducto(), false);
        }
    };

    private final String nombre;
    private final int costo;
    private final int precioProducto;

    TipoAnimal(String nombre, int costo, int precioProducto) {
        this.nombre = nombre;
        this.costo = costo;
        this.precioProducto = precioProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCosto() {
        return costo;
    }

    public int getPrecioProducto() {
        return precioProducto;
    }

    /**
     * Crea un animal sin alimentar, con su producto listo para generarse.
     *
     * @param numero identificador correlativo; {@code Granja} guarda los
     *               animales en un mapa por nombre, asi que dos animales
     *               con el mismo nombre se sobrescribirian.
     */
    public abstract Animal crear(int numero);
}
