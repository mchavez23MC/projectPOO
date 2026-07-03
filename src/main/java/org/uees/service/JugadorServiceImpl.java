package org.uees.service;

import org.uees.model.Jugador;
import org.uees.model.services.JugadorService;

public class JugadorServiceImpl implements JugadorService {


    @Override
    public int obtenerMonedas(Jugador jugador) {
        return jugador.getMonedas();
    }

    @Override
    public void quitarMonedas(int monedas, Jugador jugador) {
        int cantidadNueva = jugador.getMonedas() - monedas;
        jugador.setMonedas(cantidadNueva);
    }

}




