package org.uees.service;

import org.uees.model.Cultivo;
import org.uees.model.Parcela;
import org.uees.model.services.ParcelaService;

public class ParcelaServiceImpl implements ParcelaService {
    @Override
    public boolean tieneCultivo() {
        return false;
    }

    @Override
    public boolean puedeComprar(int monedas) {
        return false;
    }

    @Override
    public Parcela obtenerParcela() {
        return null;
    }

    @Override
    public void sembrarCultivo(Cultivo cultivo) {

    }

    @Override
    public Cultivo cosecharCultivo() {
        return null;
    }
}
