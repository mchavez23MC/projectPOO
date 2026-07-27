package com.farmville.view;

import java.util.function.Consumer;

import org.uees.model.Cultivo;
import org.uees.model.Parcela;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Widget visual de una parcela de tierra.
 *
 * <p>Es una vista pura: no decide si un cultivo esta listo ni cuanto cuesta
 * sembrar. El estado se lo entrega el controlador a traves de
 * {@link #actualizar(Parcela, Estado)}; el widget solo se pinta y avisa
 * cuando el usuario hace clic.</p>
 */
public class PlotWidget extends VBox {

    /** Estados visuales posibles de una parcela. Los decide el controlador. */
    public enum Estado { VACIA, CRECIENDO, LISTA }

    private final int numero;
    private final Label numLabel;
    private final Label iconoLabel;
    private final Label estadoLabel;

    private Estado estado = Estado.VACIA;
    private Consumer<PlotWidget> onSembrarClicked;
    private Runnable onCosecharClicked;

    /**
     * @param numero posicion de la parcela en la granja, empezando en 1.
     */
    public PlotWidget(int numero) {
        this.numero = numero;

        numLabel = new Label(String.valueOf(numero));
        numLabel.getStyleClass().add("plot-num");

        iconoLabel = new Label(".");
        iconoLabel.getStyleClass().add("crop-icon");

        estadoLabel = new Label("Vacia");
        estadoLabel.getStyleClass().add("state-label");

        setSpacing(2);
        setAlignment(Pos.CENTER);
        getStyleClass().addAll("plot", "plot-empty");
        getChildren().setAll(numLabel, iconoLabel, estadoLabel);

        setOnMouseClicked(e -> dispararAccion());
    }

    /** Numero de parcela que representa este widget (base 1). */
    public int getNumero() {
        return numero;
    }

    /**
     * Repinta el widget con los datos de la parcela.
     *
     * @param parcela parcela del dominio, solo para leer datos de despliegue.
     * @param estado  estado visual ya calculado por el controlador.
     */
    public void actualizar(Parcela parcela, Estado estado) {
        this.estado = estado;
        Cultivo cultivo = parcela.getCultivo();

        switch (estado) {
            case VACIA -> {
                iconoLabel.setText(".");
                estadoLabel.setText("Vacia");
            }
            case CRECIENDO -> {
                iconoLabel.setText(iconoDe(cultivo));
                estadoLabel.setText(cultivo.getDiasTranscurridos() + "/" + cultivo.getDiasCosecha());
            }
            case LISTA -> {
                iconoLabel.setText(iconoDe(cultivo));
                estadoLabel.setText("LISTO");
            }
        }

        getStyleClass().removeAll("plot-empty", "plot-growing", "plot-ready");
        getStyleClass().add(claseDe(estado));
    }

    /** Registra la accion a ejecutar cuando se pulsa una parcela vacia. */
    public void setOnSembrarClicked(Consumer<PlotWidget> callback) {
        this.onSembrarClicked = callback;
    }

    /** Registra la accion a ejecutar cuando se pulsa una parcela lista. */
    public void setOnCosecharClicked(Runnable callback) {
        this.onCosecharClicked = callback;
    }

    /** Propaga el clic al callback que corresponda segun el estado pintado. */
    private void dispararAccion() {
        if (estado == Estado.VACIA && onSembrarClicked != null) {
            onSembrarClicked.accept(this);
        } else if (estado == Estado.LISTA && onCosecharClicked != null) {
            onCosecharClicked.run();
        }
    }

    /** El modelo de org.uees no tiene subclases, asi que el icono sale del nombre. */
    private String iconoDe(Cultivo cultivo) {
        if (cultivo == null || cultivo.getNombre() == null) {
            return ".";
        }
        return cultivo.getNombre().toLowerCase().startsWith("ma") ? "🌽" : "🌾";
    }

    private String claseDe(Estado estado) {
        return switch (estado) {
            case VACIA -> "plot-empty";
            case CRECIENDO -> "plot-growing";
            case LISTA -> "plot-ready";
        };
    }
}
