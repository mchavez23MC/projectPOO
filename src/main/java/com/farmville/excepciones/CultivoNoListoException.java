package com.farmville.excepciones;

/** Se lanza al intentar cosechar un cultivo que aun no completa sus dias. */
public class CultivoNoListoException extends Exception {
    public CultivoNoListoException(String mensaje) {
        super(mensaje);
    }
}
