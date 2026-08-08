package org.uees.exception;

/**
 * Se lanza al intentar cobrarle al jugador mas monedas de las que tiene.
 */
public class SaldoInsuficienteException extends JuegoException {

    public SaldoInsuficienteException(int requerido, int disponible) {
        super("No tienes suficientes monedas: necesitas " + requerido
                + " y solo tienes " + disponible + ".");
    }
}
