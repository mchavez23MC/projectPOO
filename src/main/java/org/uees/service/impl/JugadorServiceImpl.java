package org.uees.service.impl;

import org.uees.exception.SaldoInsuficienteException;
import org.uees.model.Jugador;
import org.uees.service.JugadorService;

public class JugadorServiceImpl implements JugadorService {

    @Override
    public int obtenerMonedas(Jugador jugador) {
        return jugador.getMonedas();
    }

    @Override
    public void quitarMonedas(int monedas, Jugador jugador) {
        if (monedas > jugador.getMonedas()) {
            throw new SaldoInsuficienteException(monedas, jugador.getMonedas());
        }
        int cantidadNueva = jugador.getMonedas() - monedas;
        jugador.setMonedas(cantidadNueva);
    }

    @Override
    public void darMonedas(int monedas, Jugador jugador) {
        int cantidadNueva = jugador.getMonedas() + monedas;
        jugador.setMonedas(cantidadNueva);
    }

}

