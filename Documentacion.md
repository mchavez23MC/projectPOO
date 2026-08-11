# Documentación del Proyecto - FarmVille (Simulador de Granja)

## 1. Descripción General
El proyecto "ProjectPOOFinal" es un simulador de granja desarrollado en Java utilizando **JavaFX** para la interfaz gráfica. El proyecto sigue una arquitectura modular en capas inspirada en el patrón **MVC (Modelo-Vista-Controlador)**.

## 2. Arquitectura del Proyecto
El proyecto está estructurado en los siguientes paquetes principales (`org.uees`):
- `Controller`: Contiene la lógica de control del juego (`GameController`), que vincula la vista con los servicios del dominio.
- `model`: Define las entidades del dominio (Granja, Jugador, Parcela). `Cultivo`, `Animal` y `Producto` son clases abstractas con subclases concretas (`Trigo`/`Maiz`, `Gallina`/`Vaca`, `Huevo`/`Leche` respectivamente), que aportan herencia, abstracción y polimorfismo real: cada subclase sobrescribe el cálculo de ganancia, el sprite y, en el caso de los animales, el sonido y el producto que generan.
- `repository`: Contiene las clases de persistencia, específicamente `PersistenceRepo`, que guarda y carga las partidas mediante serialización binaria nativa de Java (`ObjectOutputStream`/`ObjectInputStream`) en `partida.dat`, no con GSON/JSON.
- `service`: Contiene las interfaces y sus implementaciones para la lógica de negocio (`JugadorService`, `GranjaService`, `ParcelaService`, `AnimalService`).
- `view`: Contiene las vistas en JavaFX (`MainView`) que renderizan la interfaz del juego y manejan los eventos visuales.
- `config`: Contiene configuraciones globales del juego (como `Catalogo`).
- `tiempo`: Contiene la lógica relacionada con el transcurso del tiempo dentro del juego (días de cosecha, alimentación).

## 3. Lógica Principal
El punto de entrada de la aplicación (`Main.java`) se encarga de inyectar y armar las dependencias del dominio. Se crean las instancias concretas de los servicios y repositorios, los cuales son pasados al `GameController` junto con la vista. Esto permite un alto grado de desacoplamiento. 

## 4. Persistencia de Datos
El estado del juego se guarda en el archivo local `partida.dat` mediante serialización binaria de Java (no JSON): `PersistenceRepo.save()`/`load()` escriben y leen el objeto `Granja` completo con `ObjectOutputStream`/`ObjectInputStream`. Como la serialización de Java registra la clase real de cada objeto, las subclases de `Cultivo` y `Animal` (Trigo/Maiz, Gallina/Vaca) se guardan y recuperan correctamente sin perder su tipo concreto. Se almacena y carga de manera dinámica la siguiente información:
- **Jugador**: Nombre y monedas disponibles.
- **Granja**: Nombre principal.
- **Parcelas**: ID de la parcela, precio y estado actual del cultivo plantado (días transcurridos vs. días para cosecha).
- **Animales**: Nombre del animal, producto que genera (ej. leche), estado de alimentación.

## 5. Jerarquías de herencia

```
Cultivo (abstract)          Animal (abstract)          Producto (abstract)
 ├── Trigo                   ├── Gallina                 ├── Huevo
 └── Maiz                    └── Vaca                    └── Leche
```

- `Cultivo.calcularGanancia()` es abstracto: `Trigo` siempre paga su precio base; `Maiz` premia dejarlo madurar más allá de los días de cosecha con un bono de 20% por día extra (tope de 3 días).
- `Animal.recolectar()` es un Template Method concreto en la superclase: valida que el animal esté alimentado, entrega el producto listo y genera el siguiente vía `producir()` (abstracto, sobrescrito por `Gallina`/`Vaca`). `getSprite()` y `sonido()` también son abstractos.
- `TipoCultivo` y `TipoAnimal` (en `config`) son enums que actúan como catálogo de balance y fábrica (Factory Method): exponen `crear()`, que devuelve la subclase concreta correspondiente, sin que la vista ni el controlador conozcan esas clases directamente.
