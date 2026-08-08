package org.uees.exception;

/**
 * Base para las excepciones propias del juego.
 *
 * <p>Se lanzan desde la capa de servicios cuando una regla de negocio se
 * rompe (limite excedido, saldo insuficiente, etc.) y se capturan en
 * {@code GameController}, que muestra el mensaje en rojo en el dialogo.</p>
 *
 * <p>Es una excepcion no verificada ({@code extends RuntimeException}) a
 * proposito: no rompe las firmas de las interfaces de servicio ni los
 * {@code Runnable} que usa {@code GameController} para sus opciones de
 * menu.</p>
 */
public abstract class JuegoException extends RuntimeException {

    protected JuegoException(String mensaje) {
        super(mensaje);
    }
}
