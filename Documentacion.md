# Documentación del Proyecto - FarmVille (Simulador de Granja)

## 1. Descripción General
El proyecto "ProjectPOOFinal" es un simulador de granja desarrollado en Java utilizando **JavaFX** para la interfaz gráfica y **GSON** para la persistencia de datos en formato JSON. El proyecto sigue una arquitectura modular en capas inspirada en el patrón **MVC (Modelo-Vista-Controlador)**.

## 2. Arquitectura del Proyecto
El proyecto está estructurado en los siguientes paquetes principales (`org.uees`):
- `Controller`: Contiene la lógica de control del juego (`GameController`), que vincula la vista con los servicios del dominio.
- `model`: Define las entidades del dominio (Granja, Jugador, Parcela, Cultivo, Animal).
- `repository`: Contiene las clases de persistencia, específicamente `PersistenceRepo` que utiliza la librería GSON para guardar y cargar las partidas.
- `service`: Contiene las interfaces y sus implementaciones para la lógica de negocio (`JugadorService`, `GranjaService`, `ParcelaService`, `AnimalService`).
- `view`: Contiene las vistas en JavaFX (`MainView`) que renderizan la interfaz del juego y manejan los eventos visuales.
- `config`: Contiene configuraciones globales del juego (como `Catalogo`).
- `tiempo`: Contiene la lógica relacionada con el transcurso del tiempo dentro del juego (días de cosecha, alimentación).

## 3. Lógica Principal
El punto de entrada de la aplicación (`Main.java`) se encarga de inyectar y armar las dependencias del dominio. Se crean las instancias concretas de los servicios y repositorios, los cuales son pasados al `GameController` junto con la vista. Esto permite un alto grado de desacoplamiento. 

## 4. Persistencia de Datos
El estado del juego se guarda en archivos locales de formato JSON (`partida.json` / `partida.dat`), que almacenan y cargan de manera dinámica la siguiente información:
- **Jugador**: Nombre y monedas disponibles.
- **Granja**: Nombre principal.
- **Parcelas**: ID de la parcela, precio y estado actual del cultivo plantado (días transcurridos vs. días para cosecha).
- **Animales**: Nombre del animal, producto que genera (ej. leche), estado de alimentación, y qué tipo de cultivo necesitan para alimentarse.
