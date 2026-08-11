package org.uees.service.impl;

import org.uees.config.Catalogo;
import org.uees.exception.LimiteExcedidoException;
import org.uees.model.Animal;
import org.uees.model.Cultivo;
import org.uees.model.Granja;
import org.uees.model.Parcela;
import org.uees.service.GranjaService;

import java.util.List;

public class GranjaServiceImpl implements GranjaService {

    @Override
    public void consecharParcelas(Granja granja) {
        for (Parcela parcela : granja.getParcelas().values()){
            // Solo cosechamos si la parcela tiene cultivo y está listo
            if (parcela.tieneCultivo() && parcela.getCultivo().checkCosechar()) {
                Cultivo cosechado = parcela.cosechar();
                // Sumamos el precio del cultivo a las monedas del jugador
                if(cosechado != null){
                    granja.getJugador().agregarMonedas(cosechado.calcularGanancia());
                }
            }
        }
    }

    @Override
    public void agregarAnimal(Granja granja, Animal animal) {
        if (granja.getAnimales().size() >= Catalogo.MAX_ANIMALES) {
            throw new LimiteExcedidoException("animales", Catalogo.MAX_ANIMALES);
        }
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
        if (granja.getParcelas().size() >= Catalogo.MAX_PARCELAS) {
            throw new LimiteExcedidoException("parcelas", Catalogo.MAX_PARCELAS);
        }
        granja.agregarParcela(parcela);
    }

    @Override
    public void avanzarTiempo(Granja granja, int dias) {
        granja.getTiempo().adelantarTiempo(dias);
        // Avanza el tiempo por cada cultivo de cada parcela
        for(Parcela parcela: granja.getParcelas().values()){
            // Solo avanzamos días si la parcela tiene un cultivo sembrado
            if (parcela.tieneCultivo()) {
                parcela.getCultivo().avanzarDias(dias);
            }
        }
    }

    @Override
    public List<Parcela> obtenerParcelas(Granja granja) {
        List<Parcela> listaParcelas = granja.getParcelas().values().stream().toList();
        return listaParcelas;
    }
}
