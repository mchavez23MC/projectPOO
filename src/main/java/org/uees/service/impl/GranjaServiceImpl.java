package org.uees.service.impl;

import org.uees.model.Animal;
import org.uees.model.Cultivo;
import org.uees.model.Granja;
import org.uees.model.Parcela;
import org.uees.service.GranjaService;

import java.util.List;

public class GranjaServiceImpl implements GranjaService {
    private final ParcelaServiceImpl parcelaServi;
    private final CultivoServiceImpl cultivoServi;

    public GranjaServiceImpl(ParcelaServiceImpl parcelaServi, CultivoServiceImpl cultivoServi) {
        this.parcelaServi = parcelaServi;
        this.cultivoServi = cultivoServi;
    }

    @Override
    public void consecharParcelas(Granja granja) {
        for (Parcela parcela : granja.getParcelas().values()){
            parcelaServi.cosecharCultivo(parcela);
        }

    }

    @Override
    public void agregarAnimal(Granja granja, Animal animal) {
        granja.agregarAnimal(animal);
    }

    @Override
    public List<Animal> obtenerAnimales(Granja granja) {
        return granja.getAnimales().values().stream().toList();

    }

    @Override
    public void consultarEstado(Granja granja) {

    }

    @Override
    public void agregarParcela(Granja granja, Parcela parcela) {
        granja.agregarParcela(parcela);
    }

    @Override
    public void avanzarTiempo(Granja granja, int dias) {
        granja.getTiempo().adelantarTiempo(dias);
        List<Parcela> listParcelas = granja.getParcelas().values().stream().toList();
        for(Parcela parcela: listParcelas){
            cultivoServi.avanzarDia(parcela.getCultivo(),dias);
        }

    }
}
