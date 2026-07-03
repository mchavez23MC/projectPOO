package org.uees.service;

import org.uees.model.Cultivo;
import org.uees.model.Parcela;
import org.uees.model.services.ParcelaService;

public class ParcelaServiceImpl implements ParcelaService {

    @Override
    public boolean tieneCultivo(Parcela parcela) {
        if(parcela.getCultivo() != null){
            return true;
        }else {
            return false;
        }
    }

    @Override
    public boolean puedeComprar(Parcela parcela, int monedas) {
        if(parcela.getPrecio() <= monedas){
            return true;
        }else {
            return false;
        }
    }

    @Override
    public Parcela obtenerParcela() {
        return null;
    }

    @Override
    public void sembrarCultivo(Cultivo cultivo, Parcela parcela) {
        if (!tieneCultivo(parcela)){
            parcela.setCultivo(cultivo);
        }else{
            System.out.println("Ya existe un cultivo");
        }
    }

    @Override
    public Cultivo cosecharCultivo(Parcela parcela) {

        if (!tieneCultivo(parcela)) {
            return null;
        }

        Cultivo cultivoCosechado = parcela.getCultivo();
        parcela.setCultivo(null);

        return cultivoCosechado;
    }

    @Override
    public Cultivo obtenerCultivo(Parcela parcela) {
        return null;
    }
}


