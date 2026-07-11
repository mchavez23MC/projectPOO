package com.farmville.excepciones;

/** Se lanza al intentar sembrar en una parcela que ya tiene cultivo. */
public class ParcelaOcupadaException extends Exception {
    public ParcelaOcupadaException(String mensaje) {
        super(mensaje);
    }
}
