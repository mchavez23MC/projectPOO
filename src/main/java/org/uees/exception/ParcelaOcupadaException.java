package org.uees.exception;

/**
 * Se lanza al intentar sembrar en una parcela que ya tiene un cultivo.
 */
public class ParcelaOcupadaException extends JuegoException {

    public ParcelaOcupadaException(String idParcela) {
        super("La parcela " + idParcela + " ya tiene un cultivo sembrado.");
    }
}
