package org.uees.Controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import org.uees.model.Animal;
import org.uees.model.Cultivo;
import org.uees.model.Granja;
import org.uees.model.Jugador;
import org.uees.model.Parcela;
import org.uees.model.Producto;
import org.uees.repository.adapter.JsonRepo;
import org.uees.service.AnimalService;
import org.uees.service.CultivoServices;
import org.uees.service.GranjaService;
import org.uees.service.JugadorService;
import org.uees.service.ParcelaService;
import org.uees.tiempo.Tiempo;

import com.farmville.view.AnimalWidget;
import com.farmville.view.MainView;
import com.farmville.view.PlotWidget;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.FlowPane;

/**
 * Controlador del juego: une la vista de novela visual ({@link MainView})
 * con los servicios del dominio en {@code org.uees}.
 *
 * <p>Aqui vive el guion del juego (que pantalla sigue a cual) y la traduccion
 * de cada accion del usuario a llamadas de servicio. La vista no toma ninguna
 * de estas decisiones.</p>
 *
 * <p><b>Nota:</b> algunas reglas de negocio se resuelven en este controlador
 * porque los servicios actuales todavia no las cubren (cobrar el precio de
 * una parcela o un animal, validar que el saldo alcance, y construir el texto
 * de estado de la granja). Cuando esas reglas bajen a la capa de servicios,
 * este controlador debe limitarse a delegar.</p>
 */
public class GameController {

    // ---- Parametros de balance del juego ----
    private static final int MONEDAS_INICIALES = 100;
    private static final int COSTO_PARCELA = 20;
    private static final int MAX_PARCELAS = 6;

    private static final int TRIGO_SEMILLA = 5;
    private static final int TRIGO_GANANCIA = 15;
    private static final int TRIGO_DIAS = 2;

    private static final int MAIZ_SEMILLA = 8;
    private static final int MAIZ_GANANCIA = 25;
    private static final int MAIZ_DIAS = 3;

    private static final int COSTO_GALLINA = 15;
    private static final int COSTO_VACA = 35;

    private static final int PRECIO_HUEVO = 8;
    private static final int PRECIO_LECHE = 14;

    private static final String ARCHIVO_PARTIDA = "partida.json";

    /** Opcion de menu: etiqueta visible + accion a ejecutar. */
    private record Opcion(String texto, Runnable accion) { }

    private final MainView vista;
    private final JugadorService jugadorServi;
    private final GranjaService granjaServi;
    private final ParcelaService parcelaServi;
    private final CultivoServices cultivoServi;
    private final AnimalService animalServi;
    private final JsonRepo repoJson;

    private Granja granja;
    private int contadorAnimales = 0;

    public GameController(MainView vista,
                          JugadorService jugadorServi,
                          GranjaService granjaServi,
                          ParcelaService parcelaServi,
                          CultivoServices cultivoServi,
                          AnimalService animalServi,
                          JsonRepo repoJson) {
        this.vista = vista;
        this.jugadorServi = jugadorServi;
        this.granjaServi = granjaServi;
        this.parcelaServi = parcelaServi;
        this.cultivoServi = cultivoServi;
        this.animalServi = animalServi;
        this.repoJson = repoJson;
    }

    /** Arranca el juego mostrando la pantalla de bienvenida. */
    public void iniciar() {
        pantallaBienvenida();
    }

    // ------------------------------------------------------------------
    // Bienvenida y partida inicial
    // ------------------------------------------------------------------

    private void pantallaBienvenida() {
        vista.mostrarMensajeNarrador(
                "Al fin llegas a la vieja granja que heredaste. El sol calienta los campos "
                + "y todo esta por hacer... Como te llamas, granjero?");
        vista.pedirNombreJugador("Juan", "Comenzar mi vida en la granja", this::iniciarPartida);
    }

    private void iniciarPartida(String nombre) {
        Jugador jugador = new Jugador(nombre, MONEDAS_INICIALES);
        granja = new Granja("Mi Granja", jugador,
                new LinkedHashMap<>(), new LinkedHashMap<>(), new Tiempo());

        // Estado inicial: dos parcelas, una con trigo ya listo, y dos animales.
        granjaServi.agregarParcela(granja, new Parcela("P1", COSTO_PARCELA));

        Parcela p2 = new Parcela("P2", COSTO_PARCELA);
        Cultivo trigoListo = crearCultivo("Trigo");
        trigoListo.setDiasTranscurridos(trigoListo.getDiasCosecha());
        p2.setCultivo(trigoListo);
        granjaServi.agregarParcela(granja, p2);

        Animal gallina = crearAnimal("Gallina");
        animalServi.alimentarAnimal(gallina);
        granjaServi.agregarAnimal(granja, gallina);
        granjaServi.agregarAnimal(granja, crearAnimal("Vaca"));

        refrescarHud();
        menuPrincipal("Bienvenido, " + nombre + ". Tu abuelo te dejo dos parcelas, una gallina "
                + "y una vaca. En el campo ya hay trigo listo para cosechar... "
                + "Que quieres hacer hoy?");
    }

    // ------------------------------------------------------------------
    // Menu principal
    // ------------------------------------------------------------------

    private void menuPrincipal(String texto) {
        refrescarHud();
        vista.ocultarVistaCentral();
        mostrar(texto,
                new Opcion("🌾  Atender los cultivos", this::menuCultivos),
                new Opcion("🐄  Cuidar a los animales", this::menuAnimales),
                new Opcion("🏪  Ir al mercado", this::menuMercado),
                new Opcion("📖  Ver la granja", this::verGranja),
                new Opcion("💾  Guardar / Cargar partida", this::menuPartida),
                new Opcion("🌙  Terminar el dia", this::terminarDia));
    }

    // ------------------------------------------------------------------
    // Cultivos
    // ------------------------------------------------------------------

    private void menuCultivos() {
        vista.ocultarVistaCentral();
        mostrar("Caminas hacia el campo. La tierra huele a manana fresca. "
                + "Que quieres hacer con los cultivos?",
                new Opcion("🌱  Sembrar", this::elegirParcelaParaSembrar),
                new Opcion("🌾  Cosechar", this::elegirParcelaParaCosechar),
                new Opcion("👀  Ver las parcelas", this::verParcelas),
                new Opcion("⬅  Volver", () -> menuPrincipal("Vuelves al centro de la granja. Que mas quieres hacer?")));
    }

    private void elegirParcelaParaSembrar() {
        vista.ocultarVistaCentral();
        List<Parcela> parcelas = granjaServi.obtenerParcelas(granja);
        List<Opcion> ops = new ArrayList<>();
        for (int i = 0; i < parcelas.size(); i++) {
            Parcela parcela = parcelas.get(i);
            if (!parcelaServi.tieneCultivo(parcela)) {
                final int numero = i + 1;
                ops.add(new Opcion("Parcela " + numero + " (vacia)", () -> elegirCultivo(parcela, numero)));
            }
        }
        if (ops.isEmpty()) {
            mostrar("Recorres el campo, pero no tienes parcelas vacias donde sembrar. "
                    + "Podrias cosechar primero, o comprar mas terreno en el mercado.",
                    new Opcion("⬅  Volver", this::menuCultivos));
            return;
        }
        ops.add(new Opcion("⬅  Volver", this::menuCultivos));
        mostrar("Te arrodillas junto a la tierra. En que parcela quieres sembrar?", ops);
    }

    private void elegirCultivo(Parcela parcela, int numero) {
        mostrar("Sacas tu bolsa de semillas. Que quieres sembrar en la parcela " + numero + "?",
                new Opcion("🌾  Trigo  (semilla: " + TRIGO_SEMILLA + " monedas, " + TRIGO_DIAS + " dias)",
                        () -> sembrar(parcela, numero, "Trigo", TRIGO_SEMILLA)),
                new Opcion("🌽  Maiz  (semilla: " + MAIZ_SEMILLA + " monedas, " + MAIZ_DIAS + " dias)",
                        () -> sembrar(parcela, numero, "Maiz", MAIZ_SEMILLA)),
                new Opcion("⬅  Volver", this::elegirParcelaParaSembrar));
    }

    private void sembrar(Parcela parcela, int numero, String tipo, int costoSemilla) {
        if (parcelaServi.tieneCultivo(parcela)) {
            mostrar("La parcela " + numero + " ya tiene un cultivo sembrado.",
                    new Opcion("⬅  Volver", this::menuCultivos));
            return;
        }
        if (!cobrar(costoSemilla)) {
            mostrar("Cuentas tus monedas: la semilla cuesta " + costoSemilla + " y solo tienes "
                    + jugadorServi.obtenerMonedas(granja.getJugador()) + ". El bolsillo manda en el campo...",
                    new Opcion("⬅  Volver", this::menuCultivos));
            return;
        }

        Cultivo cultivo = crearCultivo(tipo);
        parcelaServi.sembrarCultivo(cultivo, parcela);
        refrescarHud();
        mostrar("Siembras " + cultivo.getNombre().toLowerCase() + " en la parcela " + numero
                + " y riegas la tierra con cuidado. En " + cultivo.getDiasCosecha() + " dias estara listo.",
                new Opcion("🌱  Sembrar otra parcela", this::elegirParcelaParaSembrar),
                new Opcion("⬅  Volver a los cultivos", this::menuCultivos),
                new Opcion("🏡  Volver al menu principal", () -> menuPrincipal("Que mas quieres hacer hoy?")));
    }

    private void elegirParcelaParaCosechar() {
        vista.ocultarVistaCentral();
        List<Parcela> parcelas = granjaServi.obtenerParcelas(granja);
        List<Opcion> ops = new ArrayList<>();
        for (int i = 0; i < parcelas.size(); i++) {
            Parcela parcela = parcelas.get(i);
            if (estaLista(parcela)) {
                final int numero = i + 1;
                ops.add(new Opcion("Parcela " + numero + " - " + parcela.getCultivo().getNombre() + " (LISTO)",
                        () -> cosechar(parcela, numero)));
            }
        }
        if (ops.isEmpty()) {
            mostrar("Revisas los cultivos uno por uno... ninguno esta listo todavia. "
                    + "La paciencia tambien se cosecha: avanza el dia y volveran a crecer.",
                    new Opcion("⬅  Volver", this::menuCultivos));
            return;
        }
        ops.add(new Opcion("⬅  Volver", this::menuCultivos));
        mostrar("Afila la hoz! Que parcela quieres cosechar?", ops);
    }

    private void cosechar(Parcela parcela, int numero) {
        Cultivo cosechado = parcelaServi.cosecharCultivo(parcela);
        if (cosechado == null) {
            mostrar("La parcela " + numero + " esta vacia.", new Opcion("⬅  Volver", this::menuCultivos));
            return;
        }
        int ganancia = cosechado.getPrecio();
        jugadorServi.darMonedas(ganancia, granja.getJugador());
        refrescarHud();
        mostrar("Cosechas el " + cosechado.getNombre().toLowerCase() + " de la parcela " + numero
                + " y lo vendes en el pueblo. Ganas " + ganancia + " monedas!",
                new Opcion("🌾  Cosechar otra parcela", this::elegirParcelaParaCosechar),
                new Opcion("⬅  Volver a los cultivos", this::menuCultivos),
                new Opcion("🏡  Volver al menu principal", () -> menuPrincipal("Que mas quieres hacer hoy?")));
    }

    private void verParcelas() {
        List<Node> nodos = new ArrayList<>();
        nodos.add(vista.crearTituloVista("Parcelas"));
        nodos.add(gridDeParcelas());
        vista.mostrarVistaCentral(nodos);
        vista.mostrarMensajeNarrador("Contemplas tus "
                + granjaServi.obtenerParcelas(granja).size() + " parcela(s) bajo el sol...");
        opciones(new Opcion("⬅  Volver", this::menuCultivos));
    }

    // ------------------------------------------------------------------
    // Animales
    // ------------------------------------------------------------------

    private void menuAnimales() {
        vista.ocultarVistaCentral();
        mostrar("Te acercas al corral. Los animales levantan la cabeza al verte llegar. "
                + "Que quieres hacer?",
                new Opcion("🌽  Alimentar a un animal", this::elegirAnimalParaAlimentar),
                new Opcion("🧺  Recolectar productos", this::recolectar),
                new Opcion("👀  Ver el corral", this::verCorral),
                new Opcion("⬅  Volver", () -> menuPrincipal("Vuelves al centro de la granja. Que mas quieres hacer?")));
    }

    private void elegirAnimalParaAlimentar() {
        vista.ocultarVistaCentral();
        List<Opcion> ops = new ArrayList<>();
        for (Animal animal : granjaServi.obtenerAnimales(granja)) {
            if (!animal.isAlimentado()) {
                ops.add(new Opcion(iconoDe(animal) + "  " + animal.getNombre() + " (hambrienta)",
                        () -> alimentar(animal)));
            }
        }
        if (ops.isEmpty()) {
            mostrar("Revisas los comederos: todos los animales ya estan alimentados. "
                    + "Puedes pasar a recolectar sus productos.",
                    new Opcion("⬅  Volver", this::menuAnimales));
            return;
        }
        ops.add(new Opcion("⬅  Volver", this::menuAnimales));
        mostrar("Tomas un punado de alimento. A quien le toca comer?", ops);
    }

    private void alimentar(Animal animal) {
        animalServi.alimentarAnimal(animal);
        refrescarHud();
        mostrar("Alimentas a tu " + animal.getNombre().toLowerCase() + ". "
                + (esVaca(animal) ? "Muge agradecida." : "Cacarea contenta.")
                + " Ya puedes recolectar su producto.",
                new Opcion("🌽  Alimentar a otro", this::elegirAnimalParaAlimentar),
                new Opcion("🧺  Recolectar productos", this::recolectar),
                new Opcion("⬅  Volver al corral", this::menuAnimales));
    }

    private void recolectar() {
        vista.ocultarVistaCentral();
        List<Producto> recolectados = new ArrayList<>();
        int total = 0;
        StringBuilder detalle = new StringBuilder();

        for (Animal animal : granjaServi.obtenerAnimales(granja)) {
            Producto producto = animalServi.recolectarProducto(animal);
            if (producto != null) {
                recolectados.add(producto);
                total += producto.getPrecioVenta();
                if (detalle.length() > 0) {
                    detalle.append(", ");
                }
                detalle.append(producto.getNombre().toLowerCase());
                // El servicio deja el animal sin producto: le devolvemos uno nuevo
                // y lo marcamos hambriento para que pueda volver a producir.
                animal.setProducto(productoDe(animal));
                animal.setAlimentado(false);
            }
        }

        if (recolectados.isEmpty()) {
            mostrar("Buscas en los nidos y en el establo... nada por ahora. "
                    + "Alimenta a los animales para que produzcan.",
                    new Opcion("⬅  Volver", this::menuAnimales));
            return;
        }

        jugadorServi.darMonedas(total, granja.getJugador());
        refrescarHud();
        mostrar("Recolectas " + recolectados.size() + " producto(s) (" + detalle
                + ") y los vendes en el pueblo. Ganas " + total + " monedas!",
                new Opcion("⬅  Volver al corral", this::menuAnimales),
                new Opcion("🏡  Volver al menu principal", () -> menuPrincipal("Que mas quieres hacer hoy?")));
    }

    private void verCorral() {
        List<Node> nodos = new ArrayList<>();
        nodos.add(vista.crearTituloVista("Corral"));
        nodos.add(gridDeAnimales());
        vista.mostrarVistaCentral(nodos);
        vista.mostrarMensajeNarrador("Los animales pastan tranquilos en el corral...");
        opciones(new Opcion("⬅  Volver", this::menuAnimales));
    }

    // ------------------------------------------------------------------
    // Mercado
    // ------------------------------------------------------------------

    private void menuMercado() {
        vista.ocultarVistaCentral();
        mostrar("Llegas al mercado del pueblo. El vendedor te saluda con una sonrisa: "
                + "\"Que va a llevar hoy?\"",
                new Opcion("🚧  Comprar parcela (" + COSTO_PARCELA + " monedas)", this::comprarParcela),
                new Opcion("🐔  Comprar gallina (" + COSTO_GALLINA + " monedas)",
                        () -> comprarAnimal("Gallina", COSTO_GALLINA)),
                new Opcion("🐄  Comprar vaca (" + COSTO_VACA + " monedas)",
                        () -> comprarAnimal("Vaca", COSTO_VACA)),
                new Opcion("⬅  Volver", () -> menuPrincipal("Regresas del mercado. Que mas quieres hacer?")));
    }

    private void comprarParcela() {
        List<Parcela> parcelas = granjaServi.obtenerParcelas(granja);
        if (parcelas.size() >= MAX_PARCELAS) {
            mostrar("\"Lo siento\", dice el vendedor, \"ya no queda mas terreno junto a tu granja.\" "
                    + "(Maximo " + MAX_PARCELAS + " parcelas.)",
                    new Opcion("⬅  Volver al mercado", this::menuMercado));
            return;
        }
        Parcela nueva = new Parcela("P" + (parcelas.size() + 1), COSTO_PARCELA);
        if (!parcelaServi.puedeComprar(nueva, jugadorServi.obtenerMonedas(granja.getJugador()))) {
            mostrar("\"Con " + jugadorServi.obtenerMonedas(granja.getJugador()) + " monedas no alcanza, "
                    + "el terreno cuesta " + COSTO_PARCELA + ".\" El vendedor niega con la cabeza.",
                    new Opcion("⬅  Volver al mercado", this::menuMercado));
            return;
        }
        cobrar(COSTO_PARCELA);
        granjaServi.agregarParcela(granja, nueva);
        refrescarHud();
        mostrar("Firmas la escritura y el terreno es tuyo. Tu granja se extiende un poco mas: "
                + "ahora tienes " + granjaServi.obtenerParcelas(granja).size() + " parcelas.",
                new Opcion("🏪  Seguir comprando", this::menuMercado),
                new Opcion("🏡  Volver al menu principal", () -> menuPrincipal("Que mas quieres hacer hoy?")));
    }

    private void comprarAnimal(String tipo, int costo) {
        if (!cobrar(costo)) {
            mostrar("\"Con " + jugadorServi.obtenerMonedas(granja.getJugador()) + " monedas no alcanza, "
                    + "cuesta " + costo + ".\" El vendedor niega con la cabeza.",
                    new Opcion("⬅  Volver al mercado", this::menuMercado));
            return;
        }
        granjaServi.agregarAnimal(granja, crearAnimal(tipo));
        refrescarHud();
        mostrar("Un(a) " + tipo.toLowerCase() + " nuevo(a) te sigue de vuelta a la granja. "
                + "Recuerda alimentarlo(a) para que produzca.",
                new Opcion("🏪  Seguir comprando", this::menuMercado),
                new Opcion("🏡  Volver al menu principal", () -> menuPrincipal("Que mas quieres hacer hoy?")));
    }

    // ------------------------------------------------------------------
    // Ver granja / partida / fin de dia
    // ------------------------------------------------------------------

    private void verGranja() {
        List<Node> nodos = new ArrayList<>();
        nodos.add(vista.crearTituloVista("Parcelas"));
        nodos.add(gridDeParcelas());
        nodos.add(vista.crearTituloVista("Corral"));
        nodos.add(gridDeAnimales());
        vista.mostrarVistaCentral(nodos);
        vista.mostrarMensajeNarrador(resumenDeGranja());
        opciones(new Opcion("⬅  Volver", () -> menuPrincipal("Que mas quieres hacer hoy?")));
    }

    private void menuPartida() {
        vista.ocultarVistaCentral();
        mostrar("Abres tu diario de la granja. Quieres guardar tu progreso o retomar "
                + "una partida anterior?",
                new Opcion("💾  Guardar partida", this::guardar),
                new Opcion("📂  Cargar partida", this::cargar),
                new Opcion("⬅  Volver", () -> menuPrincipal("Que mas quieres hacer hoy?")));
    }

    private void guardar() {
        try {
            repoJson.save(granja);
            mostrar("Escribes cuidadosamente en tu diario... Partida guardada en "
                    + ARCHIVO_PARTIDA + ".",
                    new Opcion("⬅  Volver al menu principal", () -> menuPrincipal("Que mas quieres hacer hoy?")));
        } catch (IOException ex) {
            mostrar("Se te mancha la pagina de tinta... No se pudo guardar: " + ex.getMessage(),
                    new Opcion("⬅  Volver", this::menuPartida));
        }
    }

    private void cargar() {
        try {
            Granja cargada = repoJson.load();
            if (cargada == null) {
                mostrar("Hojeas el diario, pero las paginas estan en blanco. "
                        + "No hay ninguna partida guardada.",
                        new Opcion("⬅  Volver", this::menuPartida));
                return;
            }
            granja = normalizar(cargada);
            refrescarHud();
            menuPrincipal("Las paginas del diario cobran vida... Bienvenido de nuevo, "
                    + granja.getJugador().getNombre() + ". Que quieres hacer hoy?");
        } catch (IOException | RuntimeException ex) {
            mostrar("No se pudo cargar la partida: " + ex.getMessage(),
                    new Opcion("⬅  Volver", this::menuPartida));
        }
    }

    private void terminarDia() {
        vista.limpiarOpciones();
        vista.ocultarVistaCentral();
        vista.mostrarMensajeNarrador("El sol se esconde tras las colinas. "
                + "Cierras el granero y te vas a dormir...");
        vista.reproducirTransicionNoche(() -> {
            granjaServi.avanzarTiempo(granja, 1);
            refrescarHud();
            menuPrincipal("Amanece el dia " + granja.getTiempo().getDias()
                    + ". Los cultivos crecieron durante la noche. Que quieres hacer hoy?");
        });
    }

    // ------------------------------------------------------------------
    // Helpers de presentacion
    // ------------------------------------------------------------------

    private void mostrar(String texto, Opcion... ops) {
        mostrar(texto, List.of(ops));
    }

    private void mostrar(String texto, List<Opcion> ops) {
        vista.mostrarMensajeNarrador(texto);
        opciones(ops);
    }

    private void opciones(Opcion... ops) {
        opciones(List.of(ops));
    }

    private void opciones(List<Opcion> ops) {
        List<String> etiquetas = new ArrayList<>();
        for (Opcion op : ops) {
            etiquetas.add(op.texto());
        }
        vista.cargarOpcionesDialogo(etiquetas, indice -> ops.get(indice).accion().run());
    }

    private void refrescarHud() {
        if (granja == null) {
            return;
        }
        vista.actualizarHUD(jugadorServi.obtenerMonedas(granja.getJugador()),
                granja.getTiempo().getDias());
    }

    private FlowPane gridDeParcelas() {
        FlowPane grid = new FlowPane(12, 12);
        grid.setAlignment(Pos.CENTER);
        List<Parcela> parcelas = granjaServi.obtenerParcelas(granja);
        for (int i = 0; i < parcelas.size(); i++) {
            Parcela parcela = parcelas.get(i);
            final int numero = i + 1;

            PlotWidget widget = new PlotWidget(numero);
            widget.actualizar(parcela, estadoDe(parcela));
            widget.setOnSembrarClicked(w -> elegirCultivo(parcela, numero));
            widget.setOnCosecharClicked(() -> cosechar(parcela, numero));
            grid.getChildren().add(widget);
        }
        return grid;
    }

    private FlowPane gridDeAnimales() {
        FlowPane grid = new FlowPane(16, 12);
        grid.setAlignment(Pos.CENTER);
        for (Animal animal : granjaServi.obtenerAnimales(granja)) {
            AnimalWidget widget = new AnimalWidget();
            widget.actualizar(animal, estadoDe(animal));
            widget.setOnAlimentarClicked(() -> alimentar(animal));
            grid.getChildren().add(widget);
        }
        return grid;
    }

    /**
     * Texto de estado de la granja.
     *
     * <p>Se arma aqui porque {@code GranjaService.consultarEstado} devuelve
     * {@code void} y su implementacion actual esta vacia.</p>
     */
    private String resumenDeGranja() {
        List<Parcela> parcelas = granjaServi.obtenerParcelas(granja);
        List<Animal> animales = granjaServi.obtenerAnimales(granja);
        long listas = parcelas.stream().filter(this::estaLista).count();
        long conProducto = animales.stream().filter(Animal::isAlimentado).count();

        return "Subes a la colina y miras tu granja completa. Dia "
                + granja.getTiempo().getDias() + ", "
                + jugadorServi.obtenerMonedas(granja.getJugador()) + " monedas. Tienes "
                + parcelas.size() + " parcela(s), " + listas + " lista(s) para cosechar, y "
                + animales.size() + " animal(es), " + conProducto + " con producto por recoger.";
    }

    // ------------------------------------------------------------------
    // Reglas que todavia no cubren los servicios
    // ------------------------------------------------------------------

    /**
     * Descuenta monedas validando que el saldo alcance.
     *
     * <p>{@code JugadorService.quitarMonedas} no valida y deja el saldo en
     * negativo, asi que la comprobacion se hace aqui.</p>
     *
     * @return {@code true} si se pudo cobrar.
     */
    private boolean cobrar(int monto) {
        if (jugadorServi.obtenerMonedas(granja.getJugador()) < monto) {
            return false;
        }
        jugadorServi.quitarMonedas(monto, granja.getJugador());
        return true;
    }

    private boolean estaLista(Parcela parcela) {
        return parcelaServi.tieneCultivo(parcela) && cultivoServi.checkCosechar(parcela.getCultivo());
    }

    private PlotWidget.Estado estadoDe(Parcela parcela) {
        if (!parcelaServi.tieneCultivo(parcela)) {
            return PlotWidget.Estado.VACIA;
        }
        return cultivoServi.checkCosechar(parcela.getCultivo())
                ? PlotWidget.Estado.LISTA
                : PlotWidget.Estado.CRECIENDO;
    }

    /**
     * En {@code org.uees} un animal alimentado ya tiene su producto disponible:
     * no existe un paso intermedio de "produce al amanecer".
     */
    private AnimalWidget.Estado estadoDe(Animal animal) {
        return animal.isAlimentado()
                ? AnimalWidget.Estado.PRODUCTO_LISTO
                : AnimalWidget.Estado.HAMBRIENTA;
    }

    private Cultivo crearCultivo(String tipo) {
        if ("Maiz".equalsIgnoreCase(tipo)) {
            return new Cultivo("Maiz", MAIZ_DIAS, 0, MAIZ_GANANCIA);
        }
        return new Cultivo("Trigo", TRIGO_DIAS, 0, TRIGO_GANANCIA);
    }

    /**
     * Crea un animal con nombre unico.
     *
     * <p>{@code Granja} guarda los animales en un mapa con el nombre como
     * clave, asi que dos animales con el mismo nombre se sobrescribirian.</p>
     */
    private Animal crearAnimal(String tipo) {
        contadorAnimales++;
        String nombre = tipo + " " + contadorAnimales;
        return new Animal(nombre, productoDe(tipo), false);
    }

    private Producto productoDe(Animal animal) {
        return productoDe(esVaca(animal) ? "Vaca" : "Gallina");
    }

    private Producto productoDe(String tipo) {
        return "Vaca".equalsIgnoreCase(tipo)
                ? new Producto("Leche", PRECIO_LECHE)
                : new Producto("Huevo", PRECIO_HUEVO);
    }

    private boolean esVaca(Animal animal) {
        return animal.getNombre() != null && animal.getNombre().toLowerCase().startsWith("vaca");
    }

    private String iconoDe(Animal animal) {
        return esVaca(animal) ? "🐄" : "🐔";
    }

    /**
     * Rellena lo que el JSON guardado puede no traer.
     *
     * <p>El constructor vacio de {@code Granja} deja los mapas en {@code null},
     * y el archivo de ejemplo del repositorio no incluye el tiempo.</p>
     */
    private Granja normalizar(Granja cargada) {
        if (cargada.getParcelas() == null) {
            cargada.setParcelas(new LinkedHashMap<>());
        }
        if (cargada.getAnimales() == null) {
            cargada.setAnimales(new LinkedHashMap<>());
        }
        if (cargada.getTiempo() == null) {
            cargada.setTiempo(new Tiempo());
        }
        if (cargada.getJugador() == null) {
            cargada.setJugador(new Jugador("Granjero", MONEDAS_INICIALES));
        }
        contadorAnimales = cargada.getAnimales().size();
        return cargada;
    }
}
