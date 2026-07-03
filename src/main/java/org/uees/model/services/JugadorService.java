package org.uees.model.services;

import org.uees.model.Jugador;

public interface JugadorService {

    int obtenerMonedas(Jugador jugador);

    void quitarMonedas(int monedas, Jugador jugador);
}
