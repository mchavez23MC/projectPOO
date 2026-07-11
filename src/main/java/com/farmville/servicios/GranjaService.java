package com.farmville.servicios;

import java.util.List;
import com.farmville.modelo.Animal;

/** Acciones de alto nivel del juego (las que expone el menu principal). */
public interface GranjaService {
    void cosecharParcelas();
    void agregarAnimal(Animal animal);
    List<Animal> obtenerAnimales();
    String consultarEstado();
    void avanzarTiempo();
}
