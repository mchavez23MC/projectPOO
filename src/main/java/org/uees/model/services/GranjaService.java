package org.uees.model.services;

import org.uees.model.Animal;

import java.util.List;

public interface GranjaService {
    void consecharParcelas();
    void agregarAnimal(Animal animal);
    List<Animal> obtenerAnimales();
    void consultarEstado();
}
