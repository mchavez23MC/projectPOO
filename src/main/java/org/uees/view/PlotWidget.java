package com.farmville.view;

import java.util.function.Consumer;

import org.uees.model.Cultivo;
import org.uees.model.Parcela;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Widget visual de una parcela de tierra.
 *
 * <p>Es una vista pura: no decide si un cultivo esta listo ni cuanto cuesta
 * sembrar. El estado se lo entrega el controlador a traves de
 * {@link #actualizar(Parcela, Estado)}; el widget solo se pinta y avisa
 * cuando el usuario hace clic.</p>
 */
public final class PlotWidget extends StackPane {

    /** Estados visuales posibles de una parcela. Los decide el controlador. */
    public enum Estado { VACIA, CRECIENDO, LISTA }

    private static final double LADO_SPRITE = 52;

    private final Label numLabel;
    private final Label estadoLabel;
    private final ImageView sprite;
    private final VBox contenido;

    private Estado estado = Estado.VACIA;
    private Consumer<PlotWidget> onSembrarClicked;
    private Runnable onCosecharClicked;

    /**
     * @param numero posicion de la parcela en la granja, empezando en 1.
     */
    public PlotWidget(int numero) {
        numLabel = new Label(String.valueOf(numero));
        numLabel.getStyleClass().add("plot-num");
        StackPane.setAlignment(numLabel, Pos.TOP_LEFT);

        sprite = new ImageView();
        sprite.setSmooth(false);
        sprite.setPreserveRatio(true);
        sprite.setFitWidth(LADO_SPRITE);
        sprite.setFitHeight(LADO_SPRITE);

        estadoLabel = new Label("Vacia");
        estadoLabel.getStyleClass().add("plot-state");

        contenido = new VBox(1, sprite, estadoLabel);
        contenido.setAlignment(Pos.CENTER);

        getStyleClass().addAll("plot", "plot-empty");
        getChildren().setAll(contenido, numLabel);

        setOnMouseClicked(e -> dispararAccion());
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
                sprite.setImage(null);
                sprite.setOpacity(1);
                estadoLabel.setText("Vacia");
            }
            case CRECIENDO -> {
                // Recien sembrada se ve el brote; luego el cultivo, atenuado
                // hasta que este listo.
                boolean reciensembrada = cultivo.getDiasTranscurridos() == 0;
                sprite.setImage(Sprites.imagen(reciensembrada ? "brote" : spriteDe(cultivo)));
                sprite.setOpacity(reciensembrada ? 1 : 0.75);
                estadoLabel.setText(cultivo.getDiasTranscurridos() + " / " + cultivo.getDiasCosecha());
            }
            case LISTA -> {
                sprite.setImage(Sprites.imagen(spriteDe(cultivo)));
                sprite.setOpacity(1);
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

    /** El modelo de org.uees no tiene subclases: el sprite sale del nombre. */
    private String spriteDe(Cultivo cultivo) {
        if (cultivo == null || cultivo.getNombre() == null) {
            return "brote";
        }
        return cultivo.getNombre().toLowerCase().startsWith("ma") ? "maiz" : "trigo";
    }

    private String claseDe(Estado estado) {
        return switch (estado) {
            case VACIA -> "plot-empty";
            case CRECIENDO -> "plot-growing";
            case LISTA -> "plot-ready";
        };
    }
}
