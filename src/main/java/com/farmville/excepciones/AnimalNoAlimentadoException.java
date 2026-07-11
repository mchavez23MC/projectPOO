package com.farmville.excepciones;

/** Se lanza al intentar recolectar de un animal que no ha producido aun. */
public class AnimalNoAlimentadoException extends Exception {
    public AnimalNoAlimentadoException(String mensaje) {
        super(mensaje);
    }
}
