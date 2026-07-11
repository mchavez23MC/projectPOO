package com.farmville.excepciones;

/** Se lanza al intentar cosechar una parcela sin cultivo. */
public class ParcelaVaciaException extends Exception {
    public ParcelaVaciaException(String mensaje) {
        super(mensaje);
    }
}
