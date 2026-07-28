package org.uees.service.impl;

import org.uees.model.Cultivo;
import org.uees.model.Parcela;
import org.uees.service.ParcelaService;

public class ParcelaServiceImpl implements ParcelaService {

    @Override
    public boolean puedeComprar(Parcela parcela, int monedas) {
        if(parcela.getPrecio() <= monedas){
            return true;
        }else {
            return false;
        }
    }

    @Override
    public void sembrarCultivo(Cultivo cultivo, Parcela parcela) {
        if (!parcela.tieneCultivo()){
            parcela.setCultivo(cultivo);
        }
    }
}


