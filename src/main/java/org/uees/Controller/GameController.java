package org.uees.Controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import org.uees.config.Catalogo;
import org.uees.config.TipoAnimal;
import org.uees.config.TipoCultivo;
import org.uees.exception.JuegoException;
import org.uees.model.Animal;
import org.uees.model.Cultivo;
import org.uees.model.Granja;
import org.uees.model.Jugador;
import org.uees.model.Parcela;
import org.uees.model.Producto;
import org.uees.repository.adapter.PersistenceRepo;
import org.uees.service.AnimalService;
import org.uees.service.GranjaService;
import org.uees.service.JugadorService;
import org.uees.service.ParcelaService;
import org.uees.tiempo.Tiempo;

import org.uees.view.AnimalWidget;
import org.uees.view.MainView;
import org.uees.view.PlotWidget;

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
 * porque los servicios actuales todavia no las cubren (construir el texto
 * de estado de la granja). Cuando esa regla baje a la capa de servicios,
 * este controlador debe limitarse a delegar.</p>
 *
 * <p>Las reglas que si viven en los servicios (limite de parcelas/animales,
 * saldo insuficiente, parcela ocupada) se comunican lanzando subclases de
 * {@link JuegoException}; este controlador las atrapa y las muestra en rojo
 * via {@link MainView#mostrarMensajeError(String)}.</p>
 */
public final class GameController {

    /**
     * Opcion de menu: etiqueta, sprite opcional y accion a ejecutar.
     *
     * @param sprite nombre del arte a mostrar en el boton, o {@code null}
     *               para las opciones de navegacion, que van sin icono.
     */
    private record Opcion(String texto, String sprite, Runnable accion) {
        /** Opcion sin icono. */
        Opcion(String texto, Runnable accion) {
            this(texto, null, accion);
        }
    }

    private final MainView vista;
    private final JugadorService jugadorServi;
    private final GranjaService granjaServi;
    private final ParcelaService parcelaServi;
    private final AnimalService animalServi;
    private final PersistenceRepo repoJson;

    private Granja granja;
    private int contadorAnimales = 0;

    public GameController(MainView vista,
                          JugadorService jugadorServi,
                          GranjaService granjaServi,
                          ParcelaService parcelaServi,
                          AnimalService animalServi,
                          PersistenceRepo repoJson) {
        this.vista = vista;
        this.jugadorServi = jugadorServi;
        this.granjaServi = granjaServi;
        this.parcelaServi = parcelaServi;
        this.animalServi = animalServi;
        this.repoJson = repoJson;
    }

    /** Arranca el juego mostrando la pantalla de bienvenida. */
    public void iniciar() {
        elegirInicio();
    }

    // ------------------------------------------------------------------
    // Bienvenida y partida inicial
    // ------------------------------------------------------------------

    private void elegirInicio() {
        mostrar("Al fin llegas a la vieja granja que heredaste. Quieres retomar una "
                + "partida guardada o empezar una vida nueva en el campo?",
                new Opcion("Cargar partida", this::cargarAlInicio),
                new Opcion("Nueva partida", this::pantallaBienvenida));
    }

    private void cargarAlInicio() {
        try {
            Granja cargada = repoJson.load();
            if (cargada == null) {
                mostrar("Buscas en el cajon, pero no hay ninguna partida guardada.",
                        new Opcion("Volver", this::elegirInicio));
                return;
            }
            granja = normalizar(cargada);
            refrescarHud();
            menuPrincipal("Las paginas del diario cobran vida... Bienvenido de nuevo, "
                    + granja.getJugador().getNombre() + ". Que quieres hacer hoy?");
        } catch (IOException | ClassNotFoundException ex) {
            mostrar("El archivo de partida no se pudo leer: " + ex.getMessage(),
                    new Opcion("Volver", this::elegirInicio));
        }
    }

    private void pantallaBienvenida() {
        vista.mostrarMensajeNarrador(
                "Al fin llegas a la vieja granja que heredaste. El sol calienta los campos "
                + "y todo esta por hacer... Como te llamas, granjero?");
        vista.pedirNombreJugador("Juan", "Comenzar mi vida en la granja", this::iniciarPartida);
    }

    private void iniciarPartida(String nombre) {
        Jugador jugador = new Jugador(nombre, Catalogo.MONEDAS_INICIALES);
        granja = new Granja("Mi Granja", jugador,
                new LinkedHashMap<>(), new LinkedHashMap<>(), new Tiempo());

        // Estado inicial: dos parcelas, una con trigo ya listo, y dos animales.
        granjaServi.agregarParcela(granja, new Parcela("P1", Catalogo.COSTO_PARCELA));

        Parcela p2 = new Parcela("P2", Catalogo.COSTO_PARCELA);
        Cultivo trigoListo = TipoCultivo.TRIGO.crear();
        trigoListo.setDiasTranscurridos(trigoListo.getDiasCosecha());
        p2.setCultivo(trigoListo);
        granjaServi.agregarParcela(granja, p2);

        Animal gallina = crearAnimal(TipoAnimal.GALLINA);
        animalServi.alimentarAnimal(gallina);
        granjaServi.agregarAnimal(granja, gallina);
        granjaServi.agregarAnimal(granja, crearAnimal(TipoAnimal.VACA));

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
                new Opcion("Atender los cultivos", this::verParcelas),
                new Opcion("Cuidar a los animales", this::verCorral),
                new Opcion("Ir al mercado", this::menuMercado),
                new Opcion("Ver la granja", this::verGranja),
                new Opcion("Guardar / Cargar partida", this::menuPartida),
                new Opcion("Avanzar varios dias", this::elegirDiasAvanzar),
                new Opcion("Terminar el dia", this::terminarDia));
    }

    // ------------------------------------------------------------------
    // Cultivos
    // ------------------------------------------------------------------

    private void mostrarParcelas(String mensaje) {
        List<Node> nodos = new ArrayList<>();
        nodos.add(vista.crearTituloVista("Parcelas"));
        nodos.add(gridDeParcelas());
        vista.mostrarVistaCentral(nodos);
        vista.mostrarMensajeNarrador(mensaje);
        opciones(new Opcion("Volver", () -> menuPrincipal("Que mas quieres hacer hoy?")));
    }

    private void verParcelas() {
        mostrarParcelas("Contemplas tus "
                + granjaServi.obtenerParcelas(granja).size() + " parcela(s) bajo el sol...");
    }

    private void elegirAccionParcela(Parcela parcela, int numero) {
        if (!parcela.tieneCultivo()) {
            mostrar("Te arrodillas junto a la parcela " + numero + ". Esta vacia: quieres sembrar algo?",
                    new Opcion("Sembrar", () -> elegirCultivo(parcela, numero)),
                    new Opcion("Volver", this::verParcelas));
        } else if (estaLista(parcela)) {
            mostrar("La parcela " + numero + " tiene " + parcela.getCultivo().getNombre().toLowerCase()
                    + " listo para cosechar.",
                    new Opcion("Cosechar", () -> cosechar(parcela, numero)),
                    new Opcion("Volver", this::verParcelas));
        } else {
            Cultivo cultivo = parcela.getCultivo();
            mostrar("La parcela " + numero + " todavia esta creciendo (" + cultivo.getDiasTranscurridos()
                    + " / " + cultivo.getDiasCosecha() + " dias). Vuelve mas tarde.",
                    new Opcion("Volver", this::verParcelas));
        }
    }

    private void elegirCultivo(Parcela parcela, int numero) {
        List<Opcion> ops = new ArrayList<>();
        for (TipoCultivo tipo : TipoCultivo.values()) {
            ops.add(new Opcion(tipo.getNombre()
                    + "   (semilla: " + tipo.getCostoSemilla() + " monedas, "
                    + tipo.getDiasCosecha() + " dias)",
                    spriteDe(tipo), () -> sembrar(parcela, numero, tipo)));
        }
        ops.add(new Opcion("Volver", () -> elegirAccionParcela(parcela, numero)));
        mostrar("Sacas tu bolsa de semillas. Que quieres sembrar en la parcela " + numero + "?", ops);
    }

    private void sembrar(Parcela parcela, int numero, TipoCultivo tipo) {
        Cultivo cultivo = tipo.crear();
        try {
            jugadorServi.quitarMonedas(tipo.getCostoSemilla(), granja.getJugador());
            parcelaServi.sembrarCultivo(cultivo, parcela);
        } catch (JuegoException ex) {
            mostrarError(ex.getMessage(), new Opcion("Volver", this::verParcelas));
            return;
        }
        refrescarHud();
        mostrarParcelas("Siembras " + cultivo.getNombre().toLowerCase() + " en la parcela " + numero
                + " y riegas la tierra con cuidado. En " + cultivo.getDiasCosecha() + " dias estara listo.");
    }

    private void cosechar(Parcela parcela, int numero) {
        Cultivo cosechado = parcela.cosechar();
        if (cosechado == null) {
            mostrar("La parcela " + numero + " esta vacia.", new Opcion("Volver", this::verParcelas));
            return;
        }
        int ganancia = cosechado.getPrecio();
        jugadorServi.darMonedas(ganancia, granja.getJugador());
        refrescarHud();
        mostrarParcelas("Cosechas el " + cosechado.getNombre().toLowerCase() + " de la parcela " + numero
                + " y lo vendes en el pueblo. Ganas " + ganancia + " monedas!");
    }

    // ------------------------------------------------------------------
    // Animales
    // ------------------------------------------------------------------

    private void mostrarCorral(String mensaje) {
        List<Node> nodos = new ArrayList<>();
        nodos.add(vista.crearTituloVista("Corral"));
        nodos.add(gridDeAnimales());
        vista.mostrarVistaCentral(nodos);
        vista.mostrarMensajeNarrador(mensaje);
        opciones(new Opcion("Volver", () -> menuPrincipal("Que mas quieres hacer hoy?")));
    }

    private void verCorral() {
        mostrarCorral("Los animales pastan tranquilos en el corral...");
    }

    private void elegirAccionAnimal(Animal animal) {
        if (!animal.isAlimentado()) {
            mostrar("Te acercas a tu " + animal.getNombre().toLowerCase()
                    + ". Tiene hambre: quieres alimentarlo?",
                    new Opcion("Alimentar", () -> alimentar(animal)),
                    new Opcion("Volver", this::verCorral));
        } else {
            mostrar("Tu " + animal.getNombre().toLowerCase() + " tiene un producto listo para recolectar.",
                    new Opcion("Recolectar", () -> recolectarUno(animal)),
                    new Opcion("Volver", this::verCorral));
        }
    }

    private void alimentar(Animal animal) {
        animalServi.alimentarAnimal(animal);
        refrescarHud();
        mostrarCorral("Alimentas a tu " + animal.getNombre().toLowerCase() + ". "
                + (TipoAnimal.desde(animal) == TipoAnimal.VACA ? "Muge agradecida." : "Cacarea contenta.")
                + " Ya puedes recolectar su producto.");
    }

    private void recolectarUno(Animal animal) {
        Producto producto = animalServi.recolectarProducto(animal);
        if (producto == null) {
            mostrarCorral("Revisas a tu " + animal.getNombre().toLowerCase()
                    + "... todavia no tiene nada listo.");
            return;
        }
        // El servicio deja el animal sin producto: le devolvemos uno nuevo
        // y lo marcamos hambriento para que pueda volver a producir.
        animal.setProducto(TipoAnimal.desde(animal).crearProducto());
        animal.setAlimentado(false);

        jugadorServi.darMonedas(producto.getPrecioVenta(), granja.getJugador());
        refrescarHud();
        mostrarCorral("Recolectas " + producto.getNombre().toLowerCase() + " de tu "
                + animal.getNombre().toLowerCase() + " y lo vendes en el pueblo. Ganas "
                + producto.getPrecioVenta() + " monedas!");
    }

    // ------------------------------------------------------------------
    // Mercado
    // ------------------------------------------------------------------

    private void menuMercado() {
        vista.ocultarVistaCentral();
        List<Opcion> ops = new ArrayList<>();
        ops.add(new Opcion("Comprar parcela   (" + Catalogo.COSTO_PARCELA + " monedas)",
                "parcela", this::elegirCantidadParcelas));
        for (TipoAnimal tipo : TipoAnimal.values()) {
            ops.add(new Opcion("Comprar " + tipo.getNombre().toLowerCase()
                    + "   (" + tipo.getCosto() + " monedas)",
                    spriteDe(tipo), () -> elegirCantidadAnimales(tipo)));
        }
        ops.add(new Opcion("Volver",
                () -> menuPrincipal("Regresas del mercado. Que mas quieres hacer?")));
        mostrar("Llegas al mercado del pueblo. El vendedor te saluda con una sonrisa: "
                + "\"Que va a llevar hoy?\"", ops);
    }

    private void elegirCantidadParcelas() {
        int disponibles = Catalogo.MAX_PARCELAS - granjaServi.obtenerParcelas(granja).size();
        if (disponibles <= 0) {
            mostrar("\"Lo siento\", dice el vendedor, \"ya no queda mas terreno junto a tu granja.\" "
                    + "(Maximo " + Catalogo.MAX_PARCELAS + " parcelas.)",
                    new Opcion("Volver al mercado", this::menuMercado));
            return;
        }
        vista.mostrarMensajeNarrador("Cuantas parcelas quieres comprar? (1 - " + disponibles + ")");
        vista.pedirCantidad(1, disponibles, "Comprar", this::comprarParcelas);
    }

    private void comprarParcelas(int cantidad) {
        int costoTotal = Catalogo.COSTO_PARCELA * cantidad;
        try {
            jugadorServi.quitarMonedas(costoTotal, granja.getJugador());
            for (int i = 0; i < cantidad; i++) {
                List<Parcela> parcelas = granjaServi.obtenerParcelas(granja);
                granjaServi.agregarParcela(granja, new Parcela("P" + (parcelas.size() + 1), Catalogo.COSTO_PARCELA));
            }
        } catch (JuegoException ex) {
            mostrarError(ex.getMessage(), new Opcion("Volver al mercado", this::menuMercado));
            return;
        }
        refrescarHud();
        mostrar("Firmas la escritura y el terreno es tuyo. Tu granja se extiende un poco mas: "
                + "ahora tienes " + granjaServi.obtenerParcelas(granja).size() + " parcelas.",
                new Opcion("Seguir comprando", this::menuMercado),
                new Opcion("Volver al menu principal", () -> menuPrincipal("Que mas quieres hacer hoy?")));
    }

    private void elegirCantidadAnimales(TipoAnimal tipo) {
        int disponibles = Catalogo.MAX_ANIMALES - granjaServi.obtenerAnimales(granja).size();
        if (disponibles <= 0) {
            mostrar("\"Lo siento\", dice el vendedor, \"tu corral ya esta lleno.\" "
                    + "(Maximo " + Catalogo.MAX_ANIMALES + " animales.)",
                    new Opcion("Volver al mercado", this::menuMercado));
            return;
        }
        vista.mostrarMensajeNarrador("Cuantos(as) " + tipo.getNombre().toLowerCase()
                + "s quieres comprar? (1 - " + disponibles + ")");
        vista.pedirCantidad(1, disponibles, "Comprar", cantidad -> comprarAnimales(tipo, cantidad));
    }

    private void comprarAnimales(TipoAnimal tipo, int cantidad) {
        int costoTotal = tipo.getCosto() * cantidad;
        try {
            jugadorServi.quitarMonedas(costoTotal, granja.getJugador());
            for (int i = 0; i < cantidad; i++) {
                granjaServi.agregarAnimal(granja, crearAnimal(tipo));
            }
        } catch (JuegoException ex) {
            mostrarError(ex.getMessage(), new Opcion("Volver al mercado", this::menuMercado));
            return;
        }
        refrescarHud();
        mostrar(cantidad + " " + tipo.getNombre().toLowerCase() + "(s) nuevo(s) te siguen de vuelta a la granja. "
                + "Recuerda alimentarlos para que produzcan.",
                new Opcion("Seguir comprando", this::menuMercado),
                new Opcion("Volver al menu principal", () -> menuPrincipal("Que mas quieres hacer hoy?")));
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
        opciones(new Opcion("Volver", () -> menuPrincipal("Que mas quieres hacer hoy?")));
    }

    private void menuPartida() {
        vista.ocultarVistaCentral();
        mostrar("Abres tu diario de la granja. Quieres guardar tu progreso, retomar "
                + "una partida anterior o empezar de nuevo?",
                new Opcion("Guardar partida", this::guardar),
                new Opcion("Cargar partida", this::cargar),
                new Opcion("Nueva partida", this::confirmarNuevaPartida),
                new Opcion("Volver", () -> menuPrincipal("Que mas quieres hacer hoy?")));
    }

    private void guardar() {
        try {
            repoJson.save(granja);
            mostrar("Escribes cuidadosamente en tu diario... Partida guardada en "
                    + Catalogo.ARCHIVO_PARTIDA + ".",
                    new Opcion("Volver al menu principal", () -> menuPrincipal("Que mas quieres hacer hoy?")));
        } catch (IOException ex) {
            mostrar("Se te mancha la pagina de tinta... No se pudo guardar: " + ex.getMessage(),
                    new Opcion("Volver", this::menuPartida));
        }
    }

    private void cargar() {
        try {
            Granja cargada = repoJson.load();
            if (cargada == null) {
                mostrar("Hojeas el diario, pero las paginas estan en blanco. "
                        + "No hay ninguna partida guardada.",
                        new Opcion("Volver", this::menuPartida));
                return;
            }
            granja = normalizar(cargada);
            refrescarHud();
            menuPrincipal("Las paginas del diario cobran vida... Bienvenido de nuevo, "
                    + granja.getJugador().getNombre() + ". Que quieres hacer hoy?");
        } catch (IOException | ClassNotFoundException ex) {
            // El archivo no existe, esta danado o no encaja con el modelo actual.
            mostrar("El archivo de partida no se pudo leer: " + ex.getMessage(),
                    new Opcion("Volver", this::menuPartida));
        }
    }

    private void confirmarNuevaPartida() {
        mostrar("Seguro que quieres quemar las paginas de este diario y empezar una "
                + "granja nueva? Se perdera la partida guardada en "
                + Catalogo.ARCHIVO_PARTIDA + ".",
                new Opcion("Si, empezar de nuevo", this::nuevaPartida),
                new Opcion("No, volver", this::menuPartida));
    }

    private void nuevaPartida() {
        try {
            repoJson.borrarPartida();
        } catch (IOException ex) {
            mostrar("No se pudo borrar la partida guardada: " + ex.getMessage(),
                    new Opcion("Volver", this::menuPartida));
            return;
        }
        vista.ocultarVistaCentral();
        vista.limpiarOpciones();
        pantallaBienvenida();
    }

    /**
     * Pide cuantos dias avanzar (1 a {@link Catalogo#MAX_DIAS_AVANCE}) con un
     * campo de texto validado: la vista rechaza letras y valores fuera de rango.
     */
    private void elegirDiasAvanzar() {
        vista.ocultarVistaCentral();
        vista.mostrarMensajeNarrador("Cuantos dias quieres dejar pasar de golpe? "
                + "Escribe un numero entre 1 y " + Catalogo.MAX_DIAS_AVANCE + ".");
        vista.pedirCantidadValidada(1, Catalogo.MAX_DIAS_AVANCE, "Avanzar", this::avanzarVariosDias);
    }

    private void avanzarVariosDias(int dias) {
        vista.limpiarOpciones();
        vista.ocultarVistaCentral();
        vista.mostrarMensajeNarrador("El tiempo corre en la granja... dejas pasar " + dias + " dia(s).");
        vista.reproducirTransicionNoche(() -> {
            granjaServi.avanzarTiempo(granja, dias);
            refrescarHud();
            menuPrincipal("Amanece el dia " + granja.getTiempo().getDias()
                    + ". Pasaron " + dias + " dia(s) y los cultivos crecieron durante ese tiempo. "
                    + "Que quieres hacer hoy?");
        });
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

    /**
     * Igual que {@link #mostrar(String, Opcion...)}, pero para cuando una
     * {@link JuegoException} interrumpe una accion: el mensaje se pinta en
     * rojo para que quede claro que algo salio mal.
     */
    private void mostrarError(String texto, Opcion... ops) {
        vista.mostrarMensajeError(texto);
        opciones(List.of(ops));
    }

    private void opciones(Opcion... ops) {
        opciones(List.of(ops));
    }

    private void opciones(List<Opcion> ops) {
        List<MainView.OpcionMenu> entradas = new ArrayList<>();
        for (Opcion op : ops) {
            entradas.add(new MainView.OpcionMenu(op.texto(), op.sprite()));
        }
        vista.cargarOpcionesDialogo(entradas, indice -> ops.get(indice).accion().run());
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
            widget.setOnParcelaClicked(() -> elegirAccionParcela(parcela, numero));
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
            widget.setOnAnimalClicked(() -> elegirAccionAnimal(animal));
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
    // Helpers de estado (parcela/animal) para los widgets
    // ------------------------------------------------------------------

    private boolean estaLista(Parcela parcela) {
        return parcela.tieneCultivo() && parcela.getCultivo().checkCosechar();
    }

    private PlotWidget.Estado estadoDe(Parcela parcela) {
        if (!parcela.tieneCultivo()) {
            return PlotWidget.Estado.VACIA;
        }
        return parcela.getCultivo().checkCosechar()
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

    /** Crea un animal con numero correlativo, para que su nombre sea unico. */
    private Animal crearAnimal(TipoAnimal tipo) {
        contadorAnimales++;
        return tipo.crear(contadorAnimales);
    }

    private String spriteDe(Animal animal) {
        return spriteDe(TipoAnimal.desde(animal));
    }

    private String spriteDe(TipoAnimal tipo) {
        return tipo == TipoAnimal.VACA ? "vaca" : "gallina";
    }

    private String spriteDe(TipoCultivo tipo) {
        return tipo == TipoCultivo.MAIZ ? "maiz" : "trigo";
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
            cargada.setJugador(new Jugador("Granjero", Catalogo.MONEDAS_INICIALES));
        }
        contadorAnimales = cargada.getAnimales().size();
        return cargada;
    }
}
