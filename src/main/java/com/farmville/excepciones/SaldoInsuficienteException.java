package com.farmville.excepciones;

/** Se lanza cuando el jugador no tiene monedas suficientes para una compra. */
public class SaldoInsuficienteException extends Exception {
    public SaldoInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
