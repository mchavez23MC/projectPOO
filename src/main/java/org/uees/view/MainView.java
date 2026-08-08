package org.uees.view;

import java.util.List;
import java.util.function.Consumer;

import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Vista principal del juego, con estetica de novela visual.
 *
 * <p>Estructura: HUD arriba (dia y monedas), area de trabajo intercambiable
 * al centro (menu de opciones o tarjeta de estado) y caja de dialogo abajo
 * con el narrador.</p>
 *
 * <p><b>Vista pura.</b> No guarda la granja, no valida monedas, no avanza
 * dias ni toca archivos. Expone metodos de entrada para que el controlador
 * la pinte, y propaga las acciones del usuario mediante callbacks.</p>
 */
public final class MainView extends StackPane {

    private static final String NARRADOR = "Diario de la Granja";

    // HUD
    private Label dayLabel;
    private Label coinLabel;
    private HBox hudStats;

    // Caja de dialogo
    private Label dialogLabel;

    // Area central
    private VBox choicesBox;
    private VBox vistaBox;

    // Efectos
    private Region nightOverlay;
    private Timeline maquinaEscribir;
    private String textoCompleto = "";

    public MainView() {
        inicializarComponentesVisuales();
    }

    // ------------------------------------------------------------------
    // Construccion del layout
    // ------------------------------------------------------------------

    private void inicializarComponentesVisuales() {
        BorderPane contenido = new BorderPane();
        contenido.setPickOnBounds(false);
        contenido.setTop(construirHud());
        contenido.setCenter(construirCentro());
        contenido.setBottom(construirCajaDialogo());

        nightOverlay = new Region();
        nightOverlay.getStyleClass().add("night-overlay");
        nightOverlay.setMouseTransparent(true);
        nightOverlay.setOpacity(0);

        getStyleClass().add("sky");
        getChildren().setAll(construirFondo(), contenido, nightOverlay);
    }

    /**
     * Escenario de fondo: cielo, sol, nubes, colinas y las construcciones
     * de la granja. Se pinta de lejos a cerca para que las capas se
     * superpongan en el orden correcto.
     */
    private StackPane construirFondo() {
        Region sol = new Region();
        sol.getStyleClass().add("sun");
        sol.setMaxSize(96, 96);
        StackPane.setAlignment(sol, Pos.TOP_RIGHT);
        StackPane.setMargin(sol, new Insets(46, 90, 0, 0));

        Region colinaLejos = new Region();
        colinaLejos.getStyleClass().add("hill-far");
        colinaLejos.setMaxHeight(345);
        StackPane.setAlignment(colinaLejos, Pos.BOTTOM_CENTER);

        Region colinaCerca = new Region();
        colinaCerca.getStyleClass().add("hill-near");
        colinaCerca.setMaxHeight(258);
        StackPane.setAlignment(colinaCerca, Pos.BOTTOM_CENTER);

        StackPane fondo = new StackPane(
                sol,
                nube(118, 40, 96, 74),
                nube(84, 30, 300, 132),
                nube(140, 46, 660, 58),
                colinaLejos,
                arbolLejano(58, 26, 252),
                arbolLejano(44, 98, 268),
                colinaCerca,
                granero(),
                arbolDerecha(86, 40, 176),
                arbolDerecha(66, 122, 166));
        fondo.setMouseTransparent(true);
        return fondo;
    }

    /** Nube redondeada anclada a una posicion del cielo. */
    private Region nube(double ancho, double alto, double x, double y) {
        Region n = new Region();
        n.getStyleClass().add("cloud");
        n.setMaxSize(ancho, alto);
        n.setMinSize(ancho, alto);
        StackPane.setAlignment(n, Pos.TOP_LEFT);
        StackPane.setMargin(n, new Insets(y, 0, 0, x));
        return n;
    }

    /** Arbol sobre la colina lejana: mas pequeno y desvaido por la distancia. */
    private ImageView arbolLejano(double lado, double x, double abajo) {
        ImageView a = Sprites.vista("arbol", lado);
        a.setOpacity(0.55);
        StackPane.setAlignment(a, Pos.BOTTOM_LEFT);
        StackPane.setMargin(a, new Insets(0, 0, abajo, x));
        return a;
    }

    /**
     * Arbol de la mitad derecha, anclado al borde derecho.
     *
     * <p>Se ancla por la derecha y no por la izquierda para que siga en
     * pantalla cuando la ventana se encoge hasta su ancho minimo.</p>
     */
    private ImageView arbolDerecha(double lado, double x, double abajo) {
        ImageView a = Sprites.vista("arbol", lado);
        StackPane.setAlignment(a, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(a, new Insets(0, x, abajo, 0));
        return a;
    }

    private ImageView granero() {
        ImageView g = Sprites.vista("granero", 104);
        StackPane.setAlignment(g, Pos.BOTTOM_LEFT);
        StackPane.setMargin(g, new Insets(0, 0, 168, 74));
        return g;
    }

    private HBox construirHud() {
        Label titulo = new Label("FarmVille");
        titulo.getStyleClass().add("title-chip");

        dayLabel = new Label();
        dayLabel.getStyleClass().addAll("chip", "chip-day");

        coinLabel = new Label();
        coinLabel.getStyleClass().addAll("chip", "chip-coin");
        coinLabel.setGraphic(Sprites.vista("moneda", 20));
        coinLabel.setGraphicTextGap(7);

        hudStats = new HBox(10, dayLabel, coinLabel);
        hudStats.setAlignment(Pos.CENTER_RIGHT);
        hudStats.setVisible(false);

        Region sep = new Region();
        HBox.setHgrow(sep, Priority.ALWAYS);

        HBox hud = new HBox(10, titulo, sep, hudStats);
        hud.getStyleClass().add("hud");
        hud.setAlignment(Pos.CENTER_LEFT);
        hud.setPadding(new Insets(14, 18, 4, 18));
        return hud;
    }

    /**
     * Zona central: la tarjeta de estado arriba y el menu de opciones debajo.
     *
     * <p>Van apilados en vertical, no superpuestos: si compartieran un
     * {@code StackPane} los botones taparian el contenido de la tarjeta.</p>
     */
    private VBox construirCentro() {
        choicesBox = new VBox(10);
        choicesBox.setAlignment(Pos.CENTER);
        choicesBox.setMaxWidth(420);

        vistaBox = new VBox(10);
        vistaBox.setAlignment(Pos.TOP_CENTER);
        vistaBox.getStyleClass().add("view-card");
        vistaBox.setMaxWidth(640);
        vistaBox.setVisible(false);
        vistaBox.setManaged(false);   // sin tarjeta, no ocupa espacio

        VBox centro = new VBox(14, vistaBox, choicesBox);
        centro.setAlignment(Pos.CENTER);
        centro.setPadding(new Insets(8, 20, 8, 20));
        return centro;
    }

    /** Caja de dialogo inferior, estilo novela visual. */
    private VBox construirCajaDialogo() {
        Label speakerLabel = new Label(NARRADOR);
        speakerLabel.getStyleClass().add("name-tag");

        dialogLabel = new Label();
        dialogLabel.getStyleClass().add("vn-text");
        dialogLabel.setWrapText(true);
        dialogLabel.setMaxWidth(Double.MAX_VALUE);

        VBox panel = new VBox(8, speakerLabel, dialogLabel);
        panel.getStyleClass().add("vn-panel");
        panel.setPadding(new Insets(14, 22, 18, 22));
        // Clic sobre el dialogo: completa el texto al instante (convencion VN).
        panel.setOnMouseClicked(e -> completarTexto());

        VBox contenedor = new VBox(panel);
        contenedor.setPadding(new Insets(0, 20, 16, 20));
        return contenedor;
    }

    // ------------------------------------------------------------------
    // Entrada: metodos que usa el controlador para pintar informacion
    // ------------------------------------------------------------------

    /** Actualiza los chips de monedas y dia, y hace visible el HUD. */
    public void actualizarHUD(int monedas, int dia) {
        hudStats.setVisible(true);
        coinLabel.setText(String.valueOf(monedas));
        dayLabel.setText("Dia " + dia);
    }

    /** Escribe la narracion con efecto maquina de escribir. */
    public void mostrarMensajeNarrador(String texto) {
        dialogLabel.getStyleClass().remove("vn-text-error");
        if (maquinaEscribir != null) {
            maquinaEscribir.stop();
        }
        textoCompleto = texto == null ? "" : texto;
        dialogLabel.setText("");
        if (textoCompleto.isEmpty()) {
            return;
        }
        final int[] i = {0};
        maquinaEscribir = new Timeline(new KeyFrame(Duration.millis(16), e -> {
            i[0]++;
            dialogLabel.setText(textoCompleto.substring(0, Math.min(i[0], textoCompleto.length())));
        }));
        maquinaEscribir.setCycleCount(textoCompleto.length());
        maquinaEscribir.play();
    }

    /**
     * Escribe un mensaje de error (excepcion de negocio atrapada en el
     * controlador) con el mismo efecto de maquina de escribir, pero en rojo,
     * para que se note que algo salio mal.
     */
    public void mostrarMensajeError(String texto) {
        mostrarMensajeNarrador(texto);
        dialogLabel.getStyleClass().add("vn-text-error");
    }

    /**
     * Una entrada del menu de opciones.
     *
     * @param texto  etiqueta visible.
     * @param sprite nombre del sprite a mostrar a la izquierda, o
     *               {@code null} si la opcion no lleva icono.
     */
    public record OpcionMenu(String texto, String sprite) {

        /** Opcion sin icono. */
        public OpcionMenu(String texto) {
            this(texto, null);
        }
    }

    /**
     * Genera los botones del menu de opciones.
     *
     * @param opciones          entradas a mostrar, en orden.
     * @param seleccionCallback recibe el indice de la opcion elegida.
     */
    public void cargarOpcionesDialogo(List<OpcionMenu> opciones, Consumer<Integer> seleccionCallback) {
        choicesBox.getChildren().clear();
        for (int i = 0; i < opciones.size(); i++) {
            final int indice = i;
            OpcionMenu opcion = opciones.get(i);

            Button boton = new Button(opcion.texto());
            boton.getStyleClass().add("choice-btn");
            boton.setMaxWidth(Double.MAX_VALUE);
            if (opcion.sprite() != null) {
                boton.setGraphic(Sprites.vista(opcion.sprite(), 44));
                boton.setGraphicTextGap(12);
            }
            boton.setOnAction(e -> {
                if (seleccionCallback != null) {
                    seleccionCallback.accept(indice);
                }
            });
            choicesBox.getChildren().add(boton);
        }
        animarEntrada(choicesBox);
    }

    /**
     * Pide el nombre del jugador en la pantalla de bienvenida.
     *
     * @param nombreSugerido texto inicial del campo.
     * @param textoBoton     etiqueta del boton de confirmacion.
     * @param onConfirmar    recibe el nombre escrito (nunca vacio).
     */
    public void pedirNombreJugador(String nombreSugerido, String textoBoton, Consumer<String> onConfirmar) {
        ocultarVistaCentral();

        TextField campo = new TextField(nombreSugerido);
        campo.getStyleClass().add("name-field");
        campo.setMaxWidth(300);

        Button confirmar = new Button(textoBoton);
        confirmar.getStyleClass().add("choice-btn");
        confirmar.setMaxWidth(Double.MAX_VALUE);
        confirmar.setOnAction(e -> {
            String nombre = campo.getText() == null || campo.getText().isBlank()
                    ? nombreSugerido
                    : campo.getText().trim();
            if (onConfirmar != null) {
                onConfirmar.accept(nombre);
            }
        });
        campo.setOnAction(confirmar.getOnAction()::handle);

        choicesBox.getChildren().setAll(campo, confirmar);
        animarEntrada(choicesBox);
    }

    /**
     * Pide una cantidad entera, acotada entre {@code minimo} y {@code maximo}.
     *
     * @param minimo      valor mas bajo permitido.
     * @param maximo      valor mas alto permitido.
     * @param textoBoton  etiqueta del boton de confirmacion.
     * @param onConfirmar recibe la cantidad ya acotada al rango.
     */
    public void pedirCantidad(int minimo, int maximo, String textoBoton, Consumer<Integer> onConfirmar) {
        ocultarVistaCentral();

        TextField campo = new TextField(String.valueOf(minimo));
        campo.getStyleClass().add("name-field");
        campo.setMaxWidth(300);

        Button confirmar = new Button(textoBoton);
        confirmar.getStyleClass().add("choice-btn");
        confirmar.setMaxWidth(Double.MAX_VALUE);
        confirmar.setOnAction(e -> {
            int cantidad;
            try {
                cantidad = Integer.parseInt(campo.getText().trim());
            } catch (NumberFormatException ex) {
                cantidad = minimo;
            }
            cantidad = Math.max(minimo, Math.min(maximo, cantidad));
            if (onConfirmar != null) {
                onConfirmar.accept(cantidad);
            }
        });
        campo.setOnAction(confirmar.getOnAction()::handle);

        choicesBox.getChildren().setAll(campo, confirmar);
        animarEntrada(choicesBox);
    }

    /**
     * Pide una cantidad entera con validacion estricta: no acota en silencio,
     * sino que rechaza la entrada invalida y muestra el motivo bajo el campo.
     *
     * <p>Se protege en dos frentes: un {@link TextFormatter} que impide teclear
     * cualquier cosa que no sean digitos (nada de letras, espacios ni signos),
     * y una comprobacion al confirmar que exige un entero dentro de
     * {@code [minimo, maximo]}. El callback solo se dispara con un valor valido.</p>
     *
     * @param minimo      valor mas bajo permitido (inclusive).
     * @param maximo      valor mas alto permitido (inclusive).
     * @param textoBoton  etiqueta del boton de confirmacion.
     * @param onConfirmar recibe la cantidad ya validada.
     */
    public void pedirCantidadValidada(int minimo, int maximo, String textoBoton, Consumer<Integer> onConfirmar) {
        ocultarVistaCentral();

        TextField campo = new TextField();
        campo.getStyleClass().add("name-field");
        campo.setMaxWidth(300);
        campo.setPromptText("Numero entre " + minimo + " y " + maximo);

        // Primera barrera: el formateador solo deja escribir digitos (o campo vacio),
        // asi que las letras y los simbolos ni siquiera llegan al texto.
        campo.setTextFormatter(new TextFormatter<>(cambio ->
                cambio.getControlNewText().matches("\\d*") ? cambio : null));

        Label error = new Label();
        error.getStyleClass().add("input-error");
        error.setWrapText(true);
        error.setMaxWidth(300);
        error.setVisible(false);
        error.setManaged(false);

        Button confirmar = new Button(textoBoton);
        confirmar.getStyleClass().add("choice-btn");
        confirmar.setMaxWidth(Double.MAX_VALUE);
        confirmar.setOnAction(e -> {
            String entrada = campo.getText() == null ? "" : campo.getText().trim();
            int cantidad;
            try {
                // Segunda barrera: aunque el campo ya filtra, validamos de nuevo
                // por si llega vacio o con un numero demasiado grande para un int.
                if (entrada.isEmpty()) {
                    throw new NumberFormatException("campo vacio");
                }
                cantidad = Integer.parseInt(entrada);
            } catch (NumberFormatException ex) {
                mostrarError(error, "Escribe un numero entero valido (solo digitos), sin letras ni simbolos.");
                return;
            }
            if (cantidad < minimo || cantidad > maximo) {
                mostrarError(error, "El valor debe estar entre " + minimo + " y " + maximo + ".");
                return;
            }
            ocultarError(error);
            if (onConfirmar != null) {
                onConfirmar.accept(cantidad);
            }
        });
        campo.setOnAction(confirmar.getOnAction()::handle);

        choicesBox.getChildren().setAll(campo, error, confirmar);
        animarEntrada(choicesBox);
    }

    private void mostrarError(Label error, String mensaje) {
        error.setText(mensaje);
        error.setVisible(true);
        error.setManaged(true);
    }

    private void ocultarError(Label error) {
        error.setVisible(false);
        error.setManaged(false);
    }

    /** Muestra la tarjeta central con el contenido indicado (parcelas, corral...). */
    public void mostrarVistaCentral(List<Node> contenido) {
        vistaBox.getChildren().setAll(contenido);
        vistaBox.setVisible(true);
        vistaBox.setManaged(true);
    }

    /** Oculta la tarjeta central y deja solo el menu de opciones. */
    public void ocultarVistaCentral() {
        vistaBox.setVisible(false);
        vistaBox.setManaged(false);
        vistaBox.getChildren().clear();
    }

    /** Limpia el menu de opciones (por ejemplo durante una transicion). */
    public void limpiarOpciones() {
        choicesBox.getChildren().clear();
    }

    /**
     * Reproduce la transicion de anochecer y amanecer.
     *
     * <p>La vista solo anima: el cambio de dia lo hace el controlador dentro
     * de {@code alOscurecer}, que se ejecuta cuando la pantalla esta oscura.</p>
     *
     * @param alOscurecer accion a ejecutar en el punto mas oscuro de la transicion.
     */
    public void reproducirTransicionNoche(Runnable alOscurecer) {
        FadeTransition oscurecer = new FadeTransition(Duration.millis(900), nightOverlay);
        oscurecer.setFromValue(0);
        oscurecer.setToValue(0.75);
        oscurecer.setOnFinished(e -> {
            if (alOscurecer != null) {
                alOscurecer.run();
            }
            FadeTransition aclarar = new FadeTransition(Duration.millis(900), nightOverlay);
            aclarar.setFromValue(0.75);
            aclarar.setToValue(0);
            aclarar.play();
        });
        oscurecer.play();
    }

    /** Crea un titulo con el estilo de las tarjetas de estado. */
    public Label crearTituloVista(String texto) {
        Label titulo = new Label(texto);
        titulo.getStyleClass().add("view-title");
        return titulo;
    }

    // ------------------------------------------------------------------
    // Internos
    // ------------------------------------------------------------------

    private void completarTexto() {
        if (maquinaEscribir != null) {
            maquinaEscribir.stop();
        }
        dialogLabel.setText(textoCompleto);
    }

    private void animarEntrada(Node nodo) {
        FadeTransition ft = new FadeTransition(Duration.millis(350), nodo);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }
}
