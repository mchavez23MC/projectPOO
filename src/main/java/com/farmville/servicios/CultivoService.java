package com.farmville.servicios;

/** Contrato del ciclo de crecimiento de un cultivo. */
public interface CultivoService {
    void avanzarDia();
    boolean checkCosechar();
}
