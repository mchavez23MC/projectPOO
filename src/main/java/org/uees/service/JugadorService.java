package org.uees.service;

import org.uees.model.Jugador;

public interface JugadorService {

    int obtenerMonedas(Jugador jugador);

    void quitarMonedas(int monedas, Jugador jugador);

    void darMonedas(int monedas, Jugador jugador);
}
