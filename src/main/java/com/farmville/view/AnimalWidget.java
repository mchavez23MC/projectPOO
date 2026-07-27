package com.farmville.view;

import org.uees.model.Animal;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Widget visual de un animal del corral.
 *
 * <p>Vista pura: no sabe si alimentar cuesta monedas ni cuando produce.
 * Muestra el icono y un chip de estado que le entrega el controlador,
 * y avisa por callback cuando el usuario pulsa el animal.</p>
 */
public final class AnimalWidget extends VBox {

    /**
     * Estados visuales posibles de un animal. Los decide el controlador.
     *
     * <p>No hay un estado intermedio "alimentada, aun sin producir": en el
     * modelo actual alimentar a un animal deja su producto disponible de
     * inmediato. Si el dominio incorpora el ciclo de produccion nocturna,
     * aqui es donde hay que anadirlo.</p>
     */
    public enum Estado { HAMBRIENTA, PRODUCTO_LISTO }

    private final Label iconoLabel;
    private final Label estadoLabel;
    private final Label nombreLabel;

    private Runnable onAlimentarClicked;

    public AnimalWidget() {
        iconoLabel = new Label("🐔");
        iconoLabel.getStyleClass().add("animal-icon");

        nombreLabel = new Label();
        nombreLabel.getStyleClass().add("animal-name");

        estadoLabel = new Label("Hambrienta");
        estadoLabel.getStyleClass().add("state-label");

        setSpacing(4);
        setAlignment(Pos.CENTER);
        getStyleClass().add("animal");
        getChildren().setAll(iconoLabel, nombreLabel, estadoLabel);

        setOnMouseClicked(e -> {
            if (onAlimentarClicked != null) {
                onAlimentarClicked.run();
            }
        });
    }

    /**
     * Repinta el widget con los datos del animal.
     *
     * @param animal animal del dominio, solo para leer datos de despliegue.
     * @param estado estado visual ya calculado por el controlador.
     */
    public void actualizar(Animal animal, Estado estado) {
        iconoLabel.setText(iconoDe(animal));
        nombreLabel.setText(animal.getNombre() == null ? "" : animal.getNombre());

        estadoLabel.getStyleClass().removeAll("st-hungry", "st-ready");
        switch (estado) {
            case HAMBRIENTA -> {
                estadoLabel.setText("Hambrienta");
                estadoLabel.getStyleClass().add("st-hungry");
            }
            case PRODUCTO_LISTO -> {
                estadoLabel.setText("Producto listo");
                estadoLabel.getStyleClass().add("st-ready");
            }
        }
    }

    /** Registra la accion a ejecutar cuando se pulsa el animal. */
    public void setOnAlimentarClicked(Runnable callback) {
        this.onAlimentarClicked = callback;
    }

    /** El modelo de org.uees no tiene subclases, asi que el icono sale del nombre. */
    private String iconoDe(Animal animal) {
        if (animal == null || animal.getNombre() == null) {
            return "🐔";
        }
        return animal.getNombre().toLowerCase().startsWith("vaca") ? "🐄" : "🐔";
    }
}
