package org.uees.model.services;

import org.uees.model.Animal;
import org.uees.model.Cultivo;
import org.uees.model.Granja;

import java.util.List;

public interface GranjaService {
    void consecharParcelas(Granja granja);
    void agregarAnimal(Granja granja,Animal animal);
    List<Animal> obtenerAnimales(Granja granja );
    void consultarEstado(Granja granja);
}
