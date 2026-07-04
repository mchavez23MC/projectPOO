package org.uees.model.services;

import org.uees.model.Cultivo;
import org.uees.model.Parcela;

public interface ParcelaService {
    boolean tieneCultivo(Parcela parcela);
    boolean puedeComprar(Parcela parcela, int monedas);
    Parcela obtenerParcela();
    void sembrarCultivo(Cultivo cultivo,Parcela parcela);
    Cultivo cosecharCultivo(Parcela parcela);
    Cultivo obtenerCultivo(Parcela parcela);
}
