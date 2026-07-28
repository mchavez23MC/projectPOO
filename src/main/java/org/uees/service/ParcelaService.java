package org.uees.service;

import org.uees.model.Cultivo;
import org.uees.model.Parcela;

public interface ParcelaService {
    boolean puedeComprar(Parcela parcela, int monedas);
    void sembrarCultivo(Cultivo cultivo,Parcela parcela);
}
