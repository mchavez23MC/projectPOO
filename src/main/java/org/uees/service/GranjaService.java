package org.uees.service;

import org.uees.model.Animal;
import org.uees.model.Cultivo;
import org.uees.model.Granja;
import org.uees.model.Parcela;

import java.util.List;

public interface GranjaService {
    void consecharParcelas(Granja granja);
    void agregarAnimal(Granja granja,Animal animal);
    List<Animal> obtenerAnimales(Granja granja );
    void consultarEstado(Granja granja);
    void agregarParcela(Granja granja, Parcela parcela);
    void avanzarTiempo(Granja granja, int dias);
    List<Parcela> obtenerParcelas (Granja granja);
}
