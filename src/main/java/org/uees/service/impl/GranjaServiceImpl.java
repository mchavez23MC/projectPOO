package org.uees.service.impl;

import org.uees.model.Animal;
import org.uees.model.Cultivo;
import org.uees.model.Granja;
import org.uees.model.Parcela;
import org.uees.service.CultivoServices;
import org.uees.service.GranjaService;
import org.uees.service.ParcelaService;

import java.util.List;

public class GranjaServiceImpl implements GranjaService {
    private final ParcelaService parcelaServi;
    private final CultivoServices cultivoServi;

    public GranjaServiceImpl(ParcelaService parcelaServi, CultivoServices cultivoServi) {
        this.parcelaServi = parcelaServi;
        this.cultivoServi = cultivoServi;
    }

    @Override
    public void consecharParcelas(Granja granja) {
        for (Parcela parcela : granja.getParcelas().values()){
            // Solo cosechamos si la parcela tiene cultivo y está listo
            if (parcelaServi.tieneCultivo(parcela) && cultivoServi.checkCosechar(parcela.getCultivo())) {
                Cultivo cosechado = parcelaServi.cosecharCultivo(parcela);
                // Sumamos el precio del cultivo a las monedas del jugador
                int monedasActuales = granja.getJugador().getMonedas();
                granja.getJugador().setMonedas(monedasActuales + cosechado.getPrecio());
            }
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
            // Solo avanzamos días si la parcela tiene un cultivo sembrado
            if (parcelaServi.tieneCultivo(parcela)) {
                cultivoServi.avanzarDia(parcela.getCultivo(), dias);
            }
        }
    }

    @Override
    public List<Parcela> obtenerParcelas(Granja granja) {
        List<Parcela> listaParcelas = granja.getParcelas().values().stream().toList();
        return listaParcelas;
    }
}
