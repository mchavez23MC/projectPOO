package org.uees.service.impl;

import org.uees.exception.ParcelaOcupadaException;
import org.uees.model.Cultivo;
import org.uees.model.Parcela;
import org.uees.service.ParcelaService;

public class ParcelaServiceImpl implements ParcelaService {

    @Override
    public void sembrarCultivo(Cultivo cultivo, Parcela parcela) {
        if (parcela.tieneCultivo()) {
            throw new ParcelaOcupadaException(parcela.getId());
        }
        parcela.setCultivo(cultivo);
    }
}


