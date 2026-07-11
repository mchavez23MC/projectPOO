package com.farmville.modelo;

import java.io.Serializable;
import com.farmville.servicios.JugadorService;
import com.farmville.excepciones.SaldoInsuficienteException;

/** Persona que administra la granja. Implementa JugadorService. */
public class Jugador implements JugadorService, Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private int monedas;

    public Jugador(String nombre, int monedas) {
        this.nombre = nombre;
        this.monedas = monedas;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getMonedas() {
        return monedas;
    }

    public void setMonedas(int monedas) {
        this.monedas = monedas;
    }

    @Override
    public int obtenerMonedas() {
        return monedas;
    }

    @Override
    public void quitarMonedas(int cantidad) throws SaldoInsuficienteException {
        if (cantidad > monedas) {
            throw new SaldoInsuficienteException(
                "Saldo insuficiente: necesitas " + cantidad + " y tienes " + monedas + ".");
        }
        monedas -= cantidad;
    }

    @Override
    public void darMonedas(int cantidad) {
        monedas += cantidad;
    }
}
