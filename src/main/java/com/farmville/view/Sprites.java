package com.farmville.view;

import java.util.HashMap;
import java.util.Map;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * Carga y cachea el arte pixel del juego.
 *
 * <p>Las imagenes viven en {@code /com/farmville/img/} y se generan con
 * {@code tools/GenerarSprites.java}. Se cargan una sola vez por nombre.</p>
 */
final class Sprites {

    private static final String RUTA = "/com/farmville/img/";
    private static final Map<String, Image> CACHE = new HashMap<>();

    private Sprites() {
        // Clase de utilidad.
    }

    /**
     * Devuelve la imagen con ese nombre (sin extension).
     *
     * @throws IllegalStateException si el recurso no esta en el classpath.
     */
    static Image imagen(String nombre) {
        return CACHE.computeIfAbsent(nombre, n -> {
            var flujo = Sprites.class.getResourceAsStream(RUTA + n + ".png");
            if (flujo == null) {
                throw new IllegalStateException("Falta el sprite: " + RUTA + n + ".png");
            }
            return new Image(flujo);
        });
    }

    /**
     * Crea una vista de sprite con el filtrado suave desactivado, para que
     * el pixel art conserve el borde duro al escalarse.
     *
     * @param lado tamano en pixeles del lado mayor.
     */
    static ImageView vista(String nombre, double lado) {
        ImageView vista = new ImageView(imagen(nombre));
        vista.setSmooth(false);
        vista.setPreserveRatio(true);
        vista.setFitWidth(lado);
        vista.setFitHeight(lado);
        return vista;
    }
}
