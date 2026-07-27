package org.uees.config;

import org.uees.model.Animal;
import org.uees.model.Producto;

/**
 * Tipos de animal disponibles, su precio y el producto que generan.
 *
 * <p>Existe por la misma razon que {@link TipoCultivo}: el modelo de
 * {@code org.uees} no tiene subclases de {@link Animal}, asi que el tipo
 * se deduce del nombre. Concentrarlo aqui evita repartir comparaciones
 * de texto por el controlador y la vista.</p>
 */
public enum TipoAnimal {

    GALLINA("Gallina", 15, "Huevo", 8),
    VACA("Vaca", 35, "Leche", 14);

    private final String nombre;
    private final int costo;
    private final String nombreProducto;
    private final int precioProducto;

    TipoAnimal(String nombre, int costo, String nombreProducto, int precioProducto) {
        this.nombre = nombre;
        this.costo = costo;
        this.nombreProducto = nombreProducto;
        this.precioProducto = precioProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCosto() {
        return costo;
    }

    /**
     * Crea un animal sin alimentar, con su producto listo para generarse.
     *
     * @param numero identificador correlativo; {@code Granja} guarda los
     *               animales en un mapa por nombre, asi que dos animales
     *               con el mismo nombre se sobrescribirian.
     */
    public Animal crear(int numero) {
        return new Animal(nombre + " " + numero, crearProducto(), false);
    }

    /** Crea una instancia nueva del producto que genera este animal. */
    public Producto crearProducto() {
        return new Producto(nombreProducto, precioProducto);
    }

    /**
     * Deduce el tipo a partir del nombre del animal.
     *
     * @return el tipo correspondiente, o {@link #GALLINA} si no se reconoce.
     */
    public static TipoAnimal desde(Animal animal) {
        if (animal == null || animal.getNombre() == null) {
            return GALLINA;
        }
        String nombre = animal.getNombre().toLowerCase();
        for (TipoAnimal tipo : values()) {
            if (nombre.startsWith(tipo.nombre.toLowerCase())) {
                return tipo;
            }
        }
        return GALLINA;
    }
}
