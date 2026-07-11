package com.farmville.servicios;

import com.farmville.excepciones.SaldoInsuficienteException;

/** Contrato para operar sobre el saldo del jugador (ISP + DIP). */
public interface JugadorService {
    int obtenerMonedas();
    void quitarMonedas(int monedas) throws SaldoInsuficienteException;
    void darMonedas(int monedas);
}
