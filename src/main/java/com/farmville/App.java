package com.farmville;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.farmville.excepciones.CultivoNoListoException;
import com.farmville.excepciones.ParcelaOcupadaException;
import com.farmville.excepciones.ParcelaVaciaException;
import com.farmville.excepciones.SaldoInsuficienteException;
import com.farmville.modelo.Animal;
import com.farmville.modelo.Catalogo;
import com.farmville.modelo.Cultivo;
import com.farmville.modelo.Granja;
import com.farmville.modelo.Jugador;
import com.farmville.modelo.Parcela;
import com.farmville.modelo.Producto;
import com.farmville.modelo.Trigo;
import com.farmville.persistencia.GestorPersistencia;

import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Interfaz grafica JavaFX del Simulador de Granja (FarmVille),
 * con estilo de NOVELA VISUAL: un narrador dialoga con el jugador
 * y las acciones se eligen mediante menus de opciones por pantallas,
 * en lugar de mostrar toda la gestion de golpe.
 *
 * La vista solo llama a los servicios/metodos del modelo: la logica
 * del juego vive en las clases de dominio (Granja, Parcela, Cultivo...).
 */
public class App extends Application {

    /** Opcion de un menu de la novela visual: texto del boton + accion. */
    private record Opcion(String texto, Runnable accion) { }

    private static final String NARRADOR = "Diario de la Granja";

    private Granja granja;
    private final GestorPersistencia persistencia = new GestorPersistencia();

    // Nodos de la interfaz
    private Label coinLabel;
    private Label dayLabel;
    private HBox hudStats;
    private Label speakerLabel;
    private Label dialogLabel;
    private VBox choicesBox;
    private VBox vistaBox;          // panel central para "ver estado" (parcelas / corral)
    private StackPane centro;
    private Region nightOverlay;
    private Timeline maquinaEscribir;
    private String textoCompleto = "";

    @Override
    public void start(Stage stage) {
        BorderPane content = new BorderPane();
        content.setPickOnBounds(false);
        content.setTop(construirHud());
        content.setCenter(construirCentro());
        content.setBottom(construirCajaDialogo());

        nightOverlay = new Region();
        nightOverlay.getStyleClass().add("night-overlay");
        nightOverlay.setMouseTransparent(true);
        nightOverlay.setOpacity(0);

        StackPane root = new StackPane(construirFondo(), content, nightOverlay);
        root.getStyleClass().add("sky");

        Scene scene = new Scene(root, 960, 640);
        scene.getStylesheets().add(getClass().getResource("/com/farmville/estilos.css").toExternalForm());

        stage.setTitle("FarmVille - Simulador de Granja");
        stage.setScene(scene);
        stage.setMinWidth(820);
        stage.setMinHeight(560);
        stage.show();

        pantallaBienvenida();
    }

    // ---------------- Construccion de la interfaz ----------------

    /** Escenario de fondo dibujado con CSS: sol y colinas sobre el cielo. */
    private StackPane construirFondo() {
        Region sol = new Region();
        sol.getStyleClass().add("sun");
        sol.setMaxSize(96, 96);
        StackPane.setAlignment(sol, Pos.TOP_RIGHT);
        StackPane.setMargin(sol, new Insets(46, 90, 0, 0));

        Region colinaLejos = new Region();
        colinaLejos.getStyleClass().add("hill-far");
        colinaLejos.setMaxHeight(300);
        StackPane.setAlignment(colinaLejos, Pos.BOTTOM_CENTER);

        Region colinaCerca = new Region();
        colinaCerca.getStyleClass().add("hill-near");
        colinaCerca.setMaxHeight(210);
        StackPane.setAlignment(colinaCerca, Pos.BOTTOM_CENTER);

        StackPane fondo = new StackPane(sol, colinaLejos, colinaCerca);
        fondo.setMouseTransparent(true);
        return fondo;
    }

    private HBox construirHud() {
        Label titulo = new Label("FarmVille");
        titulo.getStyleClass().add("title-chip");

        dayLabel = new Label();
        dayLabel.getStyleClass().add("chip");
        coinLabel = new Label();
        coinLabel.getStyleClass().add("chip");

        hudStats = new HBox(10, dayLabel, coinLabel);
        hudStats.setAlignment(Pos.CENTER_RIGHT);
        hudStats.setVisible(false); // se muestra al empezar la partida

        Region sep = new Region();
        HBox.setHgrow(sep, javafx.scene.layout.Priority.ALWAYS);

        HBox hud = new HBox(10, titulo, sep, hudStats);
        hud.getStyleClass().add("hud");
        hud.setAlignment(Pos.CENTER_LEFT);
        hud.setPadding(new Insets(14, 18, 4, 18));
        return hud;
    }

    /** Zona central: aqui viven las opciones del menu o la vista de estado. */
    private StackPane construirCentro() {
        choicesBox = new VBox(10);
        choicesBox.setAlignment(Pos.CENTER);
        choicesBox.setMaxWidth(420);

        vistaBox = new VBox(10);
        vistaBox.setAlignment(Pos.TOP_CENTER);
        vistaBox.getStyleClass().add("view-card");
        vistaBox.setMaxWidth(640);
        vistaBox.setVisible(false);

        centro = new StackPane(vistaBox, choicesBox);
        centro.setPadding(new Insets(8, 20, 8, 20));
        return centro;
    }

    /** Caja de dialogo inferior, estilo novela visual. */
    private VBox construirCajaDialogo() {
        speakerLabel = new Label(NARRADOR);
        speakerLabel.getStyleClass().add("name-tag");

        dialogLabel = new Label();
        dialogLabel.getStyleClass().add("vn-text");
        dialogLabel.setWrapText(true);
        dialogLabel.setMaxWidth(Double.MAX_VALUE);

        VBox panel = new VBox(8, speakerLabel, dialogLabel);
        panel.getStyleClass().add("vn-panel");
        panel.setPadding(new Insets(14, 22, 18, 22));
        VBox contenedor = new VBox(panel);
        contenedor.setPadding(new Insets(0, 20, 16, 20));
        // Clic sobre el dialogo: completa el texto al instante (convencion VN)
        panel.setOnMouseClicked(e -> completarTexto());
        return contenedor;
    }

    // ---------------- Motor de la novela visual ----------------

    /**
     * Muestra una escena: narracion con efecto maquina de escribir
     * y un menu vertical de opciones en el centro de la pantalla.
     */
    private void escena(String texto, Opcion... opciones) {
        vistaBox.setVisible(false);
        escribir(texto);
        mostrarOpciones(opciones);
    }

    /** Muestra una vista de estado (tarjeta central) junto a la narracion. */
    private void escenaConVista(String texto, List<javafx.scene.Node> contenido, Opcion... opciones) {
        vistaBox.getChildren().setAll(contenido);
        vistaBox.setVisible(true);
        escribir(texto);
        mostrarOpciones(opciones);
    }

    private void mostrarOpciones(Opcion... opciones) {
        choicesBox.getChildren().clear();
        for (Opcion op : opciones) {
            Button b = new Button(op.texto());
            b.getStyleClass().add("choice-btn");
            b.setMaxWidth(Double.MAX_VALUE);
            b.setOnAction(e -> op.accion().run());
            choicesBox.getChildren().add(b);
        }
        FadeTransition ft = new FadeTransition(Duration.millis(350), choicesBox);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    /** Efecto maquina de escribir sobre la caja de dialogo. */
    private void escribir(String texto) {
        if (maquinaEscribir != null) {
            maquinaEscribir.stop();
        }
        textoCompleto = texto;
        dialogLabel.setText("");
        final int[] i = {0};
        maquinaEscribir = new Timeline(new KeyFrame(Duration.millis(16), e -> {
            i[0]++;
            dialogLabel.setText(texto.substring(0, Math.min(i[0], texto.length())));
        }));
        maquinaEscribir.setCycleCount(texto.length());
        maquinaEscribir.play();
    }

    private void completarTexto() {
        if (maquinaEscribir != null) {
            maquinaEscribir.stop();
        }
        dialogLabel.setText(textoCompleto);
    }

    private void refrescarHud() {
        if (granja == null) {
            return;
        }
        hudStats.setVisible(true);
        coinLabel.setText("Monedas: " + granja.getJugador().obtenerMonedas());
        dayLabel.setText("Dia " + granja.getTiempo().getDias());
    }

    // ---------------- Pantalla de bienvenida ----------------

    private void pantallaBienvenida() {
        escribir("Al fin llegas a la vieja granja que heredaste. El sol calienta los campos "
                + "y todo esta por hacer... Como te llamas, granjero?");

        TextField nombreField = new TextField("Juan");
        nombreField.getStyleClass().add("name-field");
        nombreField.setMaxWidth(300);

        Button comenzar = new Button("Comenzar mi vida en la granja");
        comenzar.getStyleClass().add("choice-btn");
        comenzar.setMaxWidth(Double.MAX_VALUE);
        comenzar.setOnAction(e -> {
            String nombre = nombreField.getText().isBlank() ? "Juan" : nombreField.getText().trim();
            iniciarPartida(nombre);
        });
        nombreField.setOnAction(comenzar.getOnAction()::handle);

        choicesBox.getChildren().setAll(nombreField, comenzar);
        vistaBox.setVisible(false);
    }

    private void iniciarPartida(String nombre) {
        Jugador jugador = new Jugador(nombre, Catalogo.MONEDAS_INICIALES);
        granja = new Granja("Mi Granja", jugador);

        // Estado inicial de ejemplo
        Parcela p1 = new Parcela("P1", Catalogo.COSTO_PARCELA);
        granja.setParcela(p1);

        Parcela p2 = new Parcela("P2", Catalogo.COSTO_PARCELA);
        Trigo trigo = new Trigo();
        trigo.setDiasTranscurridos(trigo.getDiasCosecha()); // listo para cosechar
        p2.setCultivo(trigo);
        granja.setParcela(p2);

        Animal gallina = Catalogo.crearAnimal("Gallina");
        gallina.alimentar();
        gallina.generarProducto(); // ya tiene un huevo listo
        granja.setAnimales(gallina);

        granja.setAnimales(Catalogo.crearAnimal("Vaca")); // sin alimentar

        refrescarHud();
        escena("Bienvenido, " + nombre + ". Tu abuelo te dejo dos parcelas, una gallina "
                + "y una vaca. En el campo ya hay trigo listo para cosechar... "
                + "Que quieres hacer hoy?",
                opcionesMenuPrincipal());
    }

    // ---------------- Menu principal del dia ----------------

    private Opcion[] opcionesMenuPrincipal() {
        return new Opcion[] {
            new Opcion("🌾  Atender los cultivos", this::menuCultivos),
            new Opcion("🐄  Cuidar a los animales", this::menuAnimales),
            new Opcion("🏪  Ir al mercado", this::menuMercado),
            new Opcion("📖  Ver la granja", this::verGranja),
            new Opcion("💾  Guardar / Cargar partida", this::menuPartida),
            new Opcion("🌙  Terminar el dia", this::terminarDia)
        };
    }

    private void menuPrincipal(String texto) {
        refrescarHud();
        escena(texto, opcionesMenuPrincipal());
    }

    // ---------------- Cultivos ----------------

    private void menuCultivos(){
        escena("Caminas hacia el campo. La tierra huele a manana fresca. "
                + "Que quieres hacer con los cultivos?",
                new Opcion("🌱  Sembrar", this::elegirParcelaParaSembrar),
                new Opcion("🌾  Cosechar", this::elegirParcelaParaCosechar),
                new Opcion("👀  Ver las parcelas", this::verParcelas),
                new Opcion("⬅  Volver", () -> menuPrincipal("Vuelves al centro de la granja. Que mas quieres hacer?")));
    }

    private void elegirParcelaParaSembrar() {
        List<Opcion> ops = new ArrayList<>();
        List<Parcela> parcelas = granja.getParcelas();
        for (int i = 0; i < parcelas.size(); i++) {
            if (!parcelas.get(i).tieneCultivo()) {
                final int idx = i;
                ops.add(new Opcion("Parcela " + (i + 1) + " (vacia)", () -> elegirCultivo(idx)));
            }
        }
        if (ops.isEmpty()) {
            escena("Recorres el campo, pero no tienes parcelas vacias donde sembrar. "
                    + "Podrias cosechar primero, o comprar mas terreno en el mercado.",
                    new Opcion("⬅  Volver", this::menuCultivos));
            return;
        }
        ops.add(new Opcion("⬅  Volver", this::menuCultivos));
        escena("Te arrodillas junto a la tierra. En que parcela quieres sembrar?",
                ops.toArray(new Opcion[0]));
    }

    private void elegirCultivo(int idxParcela) {
        Cultivo trigo = Catalogo.crearCultivo("Trigo");
        Cultivo maiz = Catalogo.crearCultivo("Maiz");
        escena("Sacas tu bolsa de semillas. Que quieres sembrar en la parcela "
                + (idxParcela + 1) + "?",
                new Opcion("🌾  Trigo  (semilla: " + trigo.getCosto() + " monedas, "
                        + trigo.getDiasCosecha() + " dias)", () -> sembrar(idxParcela, "Trigo")),
                new Opcion("🌽  Maiz  (semilla: " + maiz.getCosto() + " monedas, "
                        + maiz.getDiasCosecha() + " dias)", () -> sembrar(idxParcela, "Maiz")),
                new Opcion("⬅  Volver", this::elegirParcelaParaSembrar));
    }

    private void sembrar(int idxParcela, String tipo) {
        Cultivo cultivo = Catalogo.crearCultivo(tipo);
        try {
            granja.getJugador().quitarMonedas(cultivo.getCosto());
            granja.getParcelas().get(idxParcela).sembrarCultivo(cultivo);
            refrescarHud();
            escena("Siembras " + cultivo.getNombre().toLowerCase() + " en la parcela "
                    + (idxParcela + 1) + " y riegas la tierra con cuidado. En "
                    + cultivo.getDiasCosecha() + " dias estara listo.",
                    new Opcion("🌱  Sembrar otra parcela", this::elegirParcelaParaSembrar),
                    new Opcion("⬅  Volver a los cultivos", this::menuCultivos),
                    new Opcion("🏡  Volver al menu principal",
                            () -> menuPrincipal("Que mas quieres hacer hoy?")));
        } catch (SaldoInsuficienteException | ParcelaOcupadaException ex) {
            escena(ex.getMessage() + " El bolsillo manda en el campo...",
                    new Opcion("⬅  Volver", this::menuCultivos));
        }
    }

    private void elegirParcelaParaCosechar() {
        List<Opcion> ops = new ArrayList<>();
        List<Parcela> parcelas = granja.getParcelas();
        for (int i = 0; i < parcelas.size(); i++) {
            Cultivo c = parcelas.get(i).getCultivo();
            if (c != null && c.checkCosechar()) {
                final int idx = i;
                ops.add(new Opcion("Parcela " + (i + 1) + " - " + c.getNombre() + " (LISTO)",
                        () -> cosechar(idx)));
            }
        }
        if (ops.isEmpty()) {
            escena("Revisas los cultivos uno por uno... ninguno esta listo todavia. "
                    + "La paciencia tambien se cosecha: avanza el dia y volveran a crecer.",
                    new Opcion("⬅  Volver", this::menuCultivos));
            return;
        }
        ops.add(new Opcion("⬅  Volver", this::menuCultivos));
        escena("Afila la hoz! Que parcela quieres cosechar?", ops.toArray(new Opcion[0]));
    }

    private void cosechar(int idxParcela) {
        try {
            Cultivo c = granja.getParcelas().get(idxParcela).cosecharCultivo();
            int ganancia = c.cosechar();
            granja.getJugador().darMonedas(ganancia);
            refrescarHud();
            escena("Cosechas el " + c.getNombre().toLowerCase() + " de la parcela "
                    + (idxParcela + 1) + " y lo vendes en el pueblo. Ganas "
                    + ganancia + " monedas!",
                    new Opcion("🌾  Cosechar otra parcela", this::elegirParcelaParaCosechar),
                    new Opcion("⬅  Volver a los cultivos", this::menuCultivos),
                    new Opcion("🏡  Volver al menu principal",
                            () -> menuPrincipal("Que mas quieres hacer hoy?")));
        } catch (ParcelaVaciaException | CultivoNoListoException ex) {
            escena(ex.getMessage(), new Opcion("⬅  Volver", this::menuCultivos));
        }
    }

    private void verParcelas() {
        List<javafx.scene.Node> nodos = new ArrayList<>();
        Label titulo = new Label("Parcelas");
        titulo.getStyleClass().add("view-title");
        nodos.add(titulo);
        FlowPane grid = new FlowPane(12, 12);
        grid.setAlignment(Pos.CENTER);
        List<Parcela> parcelas = granja.getParcelas();
        for (int i = 0; i < parcelas.size(); i++) {
            grid.getChildren().add(nodoParcela(parcelas.get(i), i));
        }
        nodos.add(grid);
        escenaConVista("Contemplas tus " + parcelas.size() + " parcela(s) bajo el sol...",
                nodos,
                new Opcion("⬅  Volver", this::menuCultivos));
    }

    // ---------------- Animales ----------------

    private void menuAnimales() {
        escena("Te acercas al corral. Los animales levantan la cabeza al verte llegar. "
                + "Que quieres hacer?",
                new Opcion("🌽  Alimentar a un animal", this::elegirAnimalParaAlimentar),
                new Opcion("🧺  Recolectar productos", this::recolectar),
                new Opcion("👀  Ver el corral", this::verCorral),
                new Opcion("⬅  Volver", () -> menuPrincipal("Vuelves al centro de la granja. Que mas quieres hacer?")));
    }

    private void elegirAnimalParaAlimentar() {
        List<Opcion> ops = new ArrayList<>();
        List<Animal> animales = granja.getAnimales();
        for (int i = 0; i < animales.size(); i++) {
            Animal a = animales.get(i);
            if (!a.estaAlimentado()) {
                final Animal animal = a;
                final int num = i + 1;
                ops.add(new Opcion(iconoAnimal(a) + "  " + a.getNombre() + " " + num + " (hambrienta)",
                        () -> alimentar(animal)));
            }
        }
        if (ops.isEmpty()) {
            escena("Revisas los comederos: todos los animales ya estan alimentados. "
                    + "Manana daran sus productos.",
                    new Opcion("⬅  Volver", this::menuAnimales));
            return;
        }
        ops.add(new Opcion("⬅  Volver", this::menuAnimales));
        escena("Tomas un punado de alimento. A quien le toca comer?", ops.toArray(new Opcion[0]));
    }

    private void alimentar(Animal a) {
        a.alimentar();
        refrescarHud();
        escena("Alimentas a tu " + a.getNombre().toLowerCase() + ". "
                + (a.getNombre().equals("Vaca") ? "Muge agradecida." : "Cacarea contenta.")
                + " Producira al avanzar el dia.",
                new Opcion("🌽  Alimentar a otro", this::elegirAnimalParaAlimentar),
                new Opcion("⬅  Volver al corral", this::menuAnimales),
                new Opcion("🏡  Volver al menu principal",
                        () -> menuPrincipal("Que mas quieres hacer hoy?")));
    }

    private void recolectar() {
        List<Producto> productos = granja.recolectarProducto();
        if (productos.isEmpty()) {
            escena("Buscas en los nidos y en el establo... nada por ahora. "
                    + "Alimenta a los animales y avanza el dia para que produzcan.",
                    new Opcion("⬅  Volver", this::menuAnimales));
            return;
        }
        int total = 0;
        StringBuilder detalle = new StringBuilder();
        for (Producto p : productos) {
            total += p.vender();
            if (detalle.length() > 0) {
                detalle.append(", ");
            }
            detalle.append(p.getNombre().toLowerCase());
        }
        refrescarHud();
        escena("Recolectas " + productos.size() + " producto(s) (" + detalle
                + ") y los vendes en el pueblo. Ganas " + total + " monedas!",
                new Opcion("⬅  Volver al corral", this::menuAnimales),
                new Opcion("🏡  Volver al menu principal",
                        () -> menuPrincipal("Que mas quieres hacer hoy?")));
    }

    private void verCorral() {
        List<javafx.scene.Node> nodos = new ArrayList<>();
        Label titulo = new Label("Corral");
        titulo.getStyleClass().add("view-title");
        nodos.add(titulo);
        FlowPane grid = new FlowPane(16, 12);
        grid.setAlignment(Pos.CENTER);
        for (Animal a : granja.getAnimales()) {
            grid.getChildren().add(nodoAnimal(a));
        }
        nodos.add(grid);
        escenaConVista("Los animales pastan tranquilos en el corral...",
                nodos,
                new Opcion("⬅  Volver", this::menuAnimales));
    }

    // ---------------- Mercado ----------------

    private void menuMercado() {
        escena("Llegas al mercado del pueblo. El vendedor te saluda con una sonrisa: "
                + "\"Que va a llevar hoy?\"",
                new Opcion("🚧  Comprar parcela (" + Catalogo.COSTO_PARCELA + " monedas)",
                        this::comprarParcela),
                new Opcion("🐔  Comprar gallina (15 monedas)", () -> comprarAnimal("Gallina", 15)),
                new Opcion("🐄  Comprar vaca (35 monedas)", () -> comprarAnimal("Vaca", 35)),
                new Opcion("⬅  Volver", () -> menuPrincipal("Regresas del mercado. Que mas quieres hacer?")));
    }

    private void comprarParcela() {
        if (granja.getParcelas().size() >= Catalogo.MAX_PARCELAS) {
            escena("\"Lo siento\", dice el vendedor, \"ya no queda mas terreno junto a tu granja.\" "
                    + "(Maximo " + Catalogo.MAX_PARCELAS + " parcelas.)",
                    new Opcion("⬅  Volver al mercado", this::menuMercado));
            return;
        }
        try {
            granja.getJugador().quitarMonedas(Catalogo.COSTO_PARCELA);
            Parcela nueva = new Parcela("P" + (granja.getParcelas().size() + 1), Catalogo.COSTO_PARCELA);
            granja.setParcela(nueva);
            refrescarHud();
            escena("Firmas la escritura y el terreno es tuyo. Tu granja se extiende un poco mas: "
                    + "ahora tienes " + granja.getParcelas().size() + " parcelas.",
                    new Opcion("🏪  Seguir comprando", this::menuMercado),
                    new Opcion("🏡  Volver al menu principal",
                            () -> menuPrincipal("Que mas quieres hacer hoy?")));
        } catch (SaldoInsuficienteException ex) {
            escena("\"" + ex.getMessage() + "\" El vendedor niega con la cabeza.",
                    new Opcion("⬅  Volver al mercado", this::menuMercado));
        }
    }

    private void comprarAnimal(String tipo, int costo) {
        try {
            granja.getJugador().quitarMonedas(costo);
            granja.agregarAnimal(Catalogo.crearAnimal(tipo));
            refrescarHud();
            escena("Un(a) " + tipo.toLowerCase() + " nuevo(a) te sigue de vuelta a la granja. "
                    + "Recuerda alimentarlo(a) para que produzca.",
                    new Opcion("🏪  Seguir comprando", this::menuMercado),
                    new Opcion("🏡  Volver al menu principal",
                            () -> menuPrincipal("Que mas quieres hacer hoy?")));
        } catch (SaldoInsuficienteException ex) {
            escena("\"" + ex.getMessage() + "\" El vendedor niega con la cabeza.",
                    new Opcion("⬅  Volver al mercado", this::menuMercado));
        }
    }

    // ---------------- Ver granja / Guardar / Terminar dia ----------------

    private void verGranja() {
        List<javafx.scene.Node> nodos = new ArrayList<>();

        Label tParcelas = new Label("Parcelas");
        tParcelas.getStyleClass().add("view-title");
        nodos.add(tParcelas);
        FlowPane gridP = new FlowPane(12, 12);
        gridP.setAlignment(Pos.CENTER);
        List<Parcela> parcelas = granja.getParcelas();
        for (int i = 0; i < parcelas.size(); i++) {
            gridP.getChildren().add(nodoParcela(parcelas.get(i), i));
        }
        nodos.add(gridP);

        Label tCorral = new Label("Corral");
        tCorral.getStyleClass().add("view-title");
        nodos.add(tCorral);
        FlowPane gridA = new FlowPane(16, 12);
        gridA.setAlignment(Pos.CENTER);
        for (Animal a : granja.getAnimales()) {
            gridA.getChildren().add(nodoAnimal(a));
        }
        nodos.add(gridA);

        escenaConVista("Subes a la colina y miras tu granja completa: el trabajo de cada dia, "
                + "a la vista.",
                nodos,
                new Opcion("⬅  Volver", () -> menuPrincipal("Que mas quieres hacer hoy?")));
    }

    private void menuPartida() {
        escena("Abres tu diario de la granja. Quieres guardar tu progreso o retomar "
                + "una partida anterior?",
                new Opcion("💾  Guardar partida", this::guardar),
                new Opcion("📂  Cargar partida", this::cargar),
                new Opcion("⬅  Volver", () -> menuPrincipal("Que mas quieres hacer hoy?")));
    }

    private void guardar() {
        try {
            File destino = new File(GestorPersistencia.ARCHIVO);
            persistencia.guardar(granja, destino.getAbsolutePath());
            escena("Escribes cuidadosamente en tu diario... Partida guardada en "
                    + destino.getName() + ".",
                    new Opcion("⬅  Volver al menu principal",
                            () -> menuPrincipal("Que mas quieres hacer hoy?")));
        } catch (IOException ex) {
            escena("Se te mancha la pagina de tinta... No se pudo guardar: " + ex.getMessage(),
                    new Opcion("⬅  Volver", this::menuPartida));
        }
    }

    private void cargar() {
        try {
            File origen = new File(GestorPersistencia.ARCHIVO);
            if (!origen.exists()) {
                escena("Hojeas el diario, pero las paginas estan en blanco. "
                        + "No hay ninguna partida guardada.",
                        new Opcion("⬅  Volver", this::menuPartida));
                return;
            }
            granja = persistencia.cargar(origen.getAbsolutePath());
            refrescarHud();
            escena("Las paginas del diario cobran vida... Bienvenido de nuevo, "
                    + granja.getJugador().getNombre() + ". Que quieres hacer hoy?",
                    opcionesMenuPrincipal());
        } catch (IOException | ClassNotFoundException ex) {
            escena("No se pudo cargar la partida: " + ex.getMessage(),
                    new Opcion("⬅  Volver", this::menuPartida));
        }
    }

    private void terminarDia() {
        choicesBox.getChildren().clear();
        vistaBox.setVisible(false);
        escribir("El sol se esconde tras las colinas. Cierras el granero y te vas a dormir...");
        FadeTransition oscurecer = new FadeTransition(Duration.millis(900), nightOverlay);
        oscurecer.setFromValue(0);
        oscurecer.setToValue(0.75);
        oscurecer.setOnFinished(e1 -> {
            granja.avanzarTiempo();
            refrescarHud();
            FadeTransition aclarar = new FadeTransition(Duration.millis(900), nightOverlay);
            aclarar.setFromValue(0.75);
            aclarar.setToValue(0);
            aclarar.play();
            menuPrincipal("Amanece el dia " + granja.getTiempo().getDias()
                    + ". Los cultivos crecieron durante la noche y los animales alimentados "
                    + "ya tienen sus productos. Que quieres hacer hoy?");
        });
        oscurecer.play();
    }

    // ---------------- Tarjetas de estado (parcelas / animales) ----------------

    private VBox nodoParcela(Parcela p, int idx) {
        Cultivo c = p.getCultivo();
        String icono;
        String estado;
        String clase;
        if (c == null) {
            icono = ".";
            estado = "Vacia";
            clase = "plot-empty";
        } else if (c.checkCosechar()) {
            icono = iconoCultivo(c);
            estado = "LISTO";
            clase = "plot-ready";
        } else {
            icono = iconoCultivo(c);
            estado = c.getDiasTranscurridos() + "/" + c.getDiasCosecha();
            clase = "plot-growing";
        }

        Label num = new Label(String.valueOf(idx + 1));
        num.getStyleClass().add("plot-num");
        Label ico = new Label(icono);
        ico.getStyleClass().add("crop-icon");
        Label lbl = new Label(estado);
        lbl.getStyleClass().add("state-label");

        VBox box = new VBox(2, num, ico, lbl);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().addAll("plot", clase);
        return box;
    }

    private VBox nodoAnimal(Animal a) {
        Label ico = new Label(iconoAnimal(a));
        ico.getStyleClass().add("animal-icon");

        String estado;
        String clase;
        if (a.tieneProducto()) {
            estado = "Listo";
            clase = "st-ready";
        } else if (a.estaAlimentado()) {
            estado = "Alimentada";
            clase = "st-fed";
        } else {
            estado = "Hambrienta";
            clase = "st-hungry";
        }
        Label lbl = new Label(estado);
        lbl.getStyleClass().addAll("state-label", clase);

        VBox box = new VBox(4, ico, lbl);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("animal");
        return box;
    }

    private String iconoCultivo(Cultivo c) {
        return c.getNombre().startsWith("Ma") ? "🌽" : "🌾"; // maiz / trigo
    }

    private String iconoAnimal(Animal a) {
        return a.getNombre().equals("Vaca") ? "🐄" : "🐔"; // vaca / gallina
    }

    public static void main(String[] args) {
        launch(args);
    }
}
