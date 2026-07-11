package com.farmville.servicios;

import com.farmville.modelo.Cultivo;
import com.farmville.modelo.Parcela;
import com.farmville.excepciones.ParcelaOcupadaException;
import com.farmville.excepciones.ParcelaVaciaException;
import com.farmville.excepciones.CultivoNoListoException;

/** Contrato de operaciones sobre una parcela. */
public interface ParcelaService {
    boolean tieneCultivo();
    boolean puedeComprar(int monedas);
    Parcela obtenerParcela();
    void sembrarCultivo(Cultivo cultivo) throws ParcelaOcupadaException;
    Cultivo cosecharCultivo() throws ParcelaVaciaException, CultivoNoListoException;
    Cultivo obtenerCultivo();
}
