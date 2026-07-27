package org.uees;

import com.farmville.App;

public class Main {
    public static void main(String[] args) {
        App.main(args);
import org.uees.Controller.GameController;
import org.uees.config.Catalogo;
import org.uees.repository.adapter.JsonRepo;
import org.uees.service.AnimalService;
import org.uees.service.CultivoServices;
import org.uees.service.GranjaService;
import org.uees.service.JugadorService;
import org.uees.service.ParcelaService;
import org.uees.service.impl.AnimalServiceImpl;
import org.uees.service.impl.CultivoServiceImpl;
import org.uees.service.impl.GranjaServiceImpl;
import org.uees.service.impl.JugadorServiceImpl;
import org.uees.service.impl.ParcelaServiceImpl;

import com.farmville.view.MainView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Punto de entrada del juego.
 *
 * <p>Arma las dependencias (servicios y repositorio), crea la vista y se la
 * entrega al controlador, que es quien registra los callbacks.</p>
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        // 1. Servicios del dominio (se inyectan por interfaz, no por clase concreta).
        JugadorService jugadorServi = new JugadorServiceImpl();
        ParcelaService parcelaServi = new ParcelaServiceImpl();
        CultivoServices cultivoServi = new CultivoServiceImpl();
        AnimalService animalServi = new AnimalServiceImpl();
        GranjaService granjaServi = new GranjaServiceImpl(parcelaServi, cultivoServi);
        JsonRepo repoJson = new JsonRepo(Catalogo.ARCHIVO_PARTIDA);

        // 2. Vista pura.
        MainView vista = new MainView();

        // 3. Controlador: vincula la vista con los servicios.
        GameController controlador = new GameController(
                vista, jugadorServi, granjaServi, parcelaServi, cultivoServi, animalServi, repoJson);

        // 4. Escena.
        Scene escena = new Scene(vista, 960, 640);
        escena.getStylesheets().add(
                Main.class.getResource("/com/farmville/estilos.css").toExternalForm());

        stage.setTitle("FarmVille - Simulador de Granja");
        stage.setScene(escena);
        stage.setMinWidth(820);
        stage.setMinHeight(560);
        stage.show();

        // 5. Arranca el guion del juego.
        controlador.iniciar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
