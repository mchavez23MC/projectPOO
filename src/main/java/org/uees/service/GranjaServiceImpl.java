package org.uees.service;

import org.uees.model.Animal;
import org.uees.model.Granja;
import org.uees.model.Parcela;
import org.uees.model.services.GranjaService;


import java.util.List;

public class GranjaServiceImpl implements GranjaService {
    private ParcelaServiceImpl parcelaServices;

    public GranjaServiceImpl(ParcelaServiceImpl parcelaServices) {
        this.parcelaServices = parcelaServices;
    }


    @Override
    public void consecharParcelas(Granja granja) {
        for (Parcela p : granja.getParcelas().values()) {

            if (parcelaServices.tieneCultivo(p)) {
                parcelaServices.cosecharCultivo(p);
            }
        }
    }

    @Override
    public void agregarAnimal(Granja granja, Animal animal) {

    }

    @Override
    public List<Animal> obtenerAnimales(Granja granja) {
        return List.of();
    }

    @Override
    public void consultarEstado(Granja granja) {

    }
}
