package org.uees.model.services;

import org.uees.model.Cultivo;
import org.uees.model.Parcela;

public interface ParcelaService {
    boolean tieneCultivo();
    boolean puedeComprar(int monedas);
    Parcela obtenerParcela();
    void sembrarCultivo(Cultivo cultivo);
    Cultivo cosecharCultivo();
}
