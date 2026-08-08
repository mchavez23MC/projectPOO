package org.uees.exception;

/**
 * Se lanza al intentar agregar un recurso (parcela, animal) que ya llego
 * a su tope, definido en {@code Catalogo}.
 */
public class LimiteExcedidoException extends JuegoException {

    public LimiteExcedidoException(String recurso, int limite) {
        super("Has alcanzado el limite de " + recurso + " (" + limite + ").");
    }
}
