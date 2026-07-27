package com.farmville.view;

import org.uees.model.Animal;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

/**
 * Widget visual de un animal del corral.
 *
 * <p>Vista pura: no sabe si alimentar cuesta monedas ni cuando produce.
 * Muestra el sprite y un chip de estado que le entrega el controlador,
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

    private static final double LADO_SPRITE = 60;

    private final ImageView sprite;
    private final Label estadoLabel;
    private final Label nombreLabel;

    private Runnable onAlimentarClicked;

    public AnimalWidget() {
        sprite = new ImageView();
        sprite.setSmooth(false);
        sprite.setPreserveRatio(true);
        sprite.setFitWidth(LADO_SPRITE);
        sprite.setFitHeight(LADO_SPRITE);

        nombreLabel = new Label();
        nombreLabel.getStyleClass().add("animal-name");

        estadoLabel = new Label("Hambrienta");
        estadoLabel.getStyleClass().add("state-chip");

        setSpacing(3);
        setAlignment(Pos.CENTER);
        getStyleClass().add("animal");
        getChildren().setAll(sprite, nombreLabel, estadoLabel);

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
        sprite.setImage(Sprites.imagen(spriteDe(animal)));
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

    /** El modelo de org.uees no tiene subclases: el sprite sale del nombre. */
    private String spriteDe(Animal animal) {
        if (animal == null || animal.getNombre() == null) {
            return "gallina";
        }
        return animal.getNombre().toLowerCase().startsWith("vaca") ? "vaca" : "gallina";
    }
}
