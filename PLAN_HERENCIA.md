# Plan de mitigación — Herencia, abstracción y polimorfismo

**Proyecto:** ProjectPOOFinal (FarmVille — org.uees)
**Riesgo que mitiga:** ausencia de clases abstractas, subclases y sobrescritura en la capa `model`.
**Puntos en juego:** 20 pts (1er parcial: herencia/abstracción 10 + polimorfismo 10) + parte de "Clases abstractas / sobrescritura de métodos" del 2do parcial + refuerzo indirecto de SOLID (10 pts).

---

## 1. Diagnóstico

| Síntoma en el código | Archivo | Por qué es un problema |
|---|---|---|
| `Cultivo` es clase concreta plana; Trigo y Maíz solo se distinguen por el campo `nombre` | `model/Cultivo.java` | No hay abstracción ni sobrescritura que mostrar |
| `Animal` es clase concreta plana; Gallina y Vaca solo se distinguen por `nombre` | `model/Animal.java` | Idem |
| `TipoAnimal.desde(animal)` decide el tipo con `nombre.startsWith(...)` | `config/TipoAnimal.java` | Sustituye polimorfismo por comparación de strings; frágil |
| `spriteDe()` con ternarios repetido en 3 clases | `GameController`, `AnimalWidget`, `PlotWidget` | Lógica de tipo dispersa; viola Open/Closed |
| `recolectarUno()` recrea el producto y marca hambriento a mano | `Controller/GameController.java` | Regla de dominio viviendo en el controlador |
| Única clase abstracta del proyecto: `JuegoException` | `exception/` | No cubre el requisito, que apunta al modelo del juego |

---

## 2. Diseño objetivo

Tres jerarquías. Cada una con **al menos un método abstracto sobrescrito de forma realmente distinta** — no basta con devolver un string diferente; el profesor puede pedir sustentar por qué existe la jerarquía.

### 2.1 `Producto` (la más aislada — se hace primero)

```
Producto (abstract)
 ├── nombre : String
 ├── precioBase : int
 ├── + getPrecioVenta() : int          <- abstracto
 └── + getNombre() : String
     ├── Huevo  -> getPrecioVenta() = precioBase
     └── Leche  -> getPrecioVenta() = precioBase  (o con bonus, ver 2.4)
```

### 2.2 `Cultivo`

```
Cultivo (abstract, Serializable)
 ├── nombre, diasCosecha, diasTranscurridos, precio  (protected)
 ├── + checkCosechar() : boolean       <- concreto, se hereda
 ├── + avanzarDias(int) : void         <- concreto, se hereda
 ├── + calcularGanancia() : int        <- ABSTRACTO
 └── + getSprite() : String            <- ABSTRACTO
     ├── Trigo : calcularGanancia() = precio                (rinde fijo, madura en 2 días)
     └── Maiz  : calcularGanancia() = precio + bonus por días extra de maduración
```

**Sobrescritura con sustancia:** `Trigo` paga siempre lo mismo; `Maiz` premia dejarlo madurar más allá de `diasCosecha` (p. ej. +20% por cada día extra, con tope). Eso da una diferencia de comportamiento defendible, no cosmética.

### 2.3 `Animal`

```
Animal (abstract, Serializable)
 ├── nombre, alimentado, producto  (protected)
 ├── + alimentar() : void              <- concreto
 ├── + puedeProducir() : boolean       <- concreto
 ├── + recolectar() : Producto         <- concreto, usa producir() (Template Method)
 ├── + producir() : Producto           <- ABSTRACTO
 ├── + getSprite() : String            <- ABSTRACTO
 └── + sonido() : String               <- ABSTRACTO  ("Muge agradecida" / "Cacarea contenta")
     ├── Gallina : producir() = new Huevo()
     └── Vaca    : producir() = new Leche()
```

`recolectar()` es el **Template Method**: valida que esté alimentada, devuelve el producto actual, genera el siguiente vía `producir()` y deja al animal hambriento. Esto absorbe el parche que hoy vive en `GameController.recolectarUno()`.

### 2.4 Qué pasa con los enums `TipoAnimal` / `TipoCultivo`

**No se borran, se degradan a fábricas** (Factory Method). Siguen siendo el catálogo de balance y siguen alimentando el menú del mercado con `values()`, pero ahora devuelven la subclase concreta:

```java
TRIGO { public Cultivo crear() { return new Trigo(); } },
MAIZ  { public Cultivo crear() { return new Maiz();  } };
public abstract Cultivo crear();
```

**Y se elimina `TipoAnimal.desde(Animal)`** — el método que hace string matching. Todo lo que lo usaba pasa a llamar al método polimórfico del propio animal.

---

## 3. Ejecución por fases

Cada fase termina con el proyecto compilando (`mvn clean compile`) y ejecutable. No se pasa a la siguiente sin eso.

### Fase 0 — Preparación (10 min)
- Crear rama: `git checkout -b refactor/herencia`
- **Borrar `partida.dat`** (ver riesgo R1) y avisar al equipo de que las partidas guardadas quedan obsoletas.
- Confirmar build verde de partida.

### Fase 1 — Jerarquía `Producto` (30 min)
- `Producto` → abstracta con `getPrecioVenta()` abstracto.
- Crear `Huevo`, `Leche` en `model/`.
- Ajustar `TipoAnimal.crearProducto()` para devolver la subclase.
- *Superficie de impacto:* mínima — solo `TipoAnimal` y la lectura en `GameController.recolectarUno()`.

### Fase 2 — Jerarquía `Cultivo` (1 h)
- `Cultivo` → abstracta; añadir `calcularGanancia()` y `getSprite()` abstractos.
- Crear `Trigo`, `Maiz`.
- `TipoCultivo` → fábrica con cuerpo por constante.
- `GameController.cosechar()`: `cosechado.getPrecio()` → `cosechado.calcularGanancia()`.
- `GranjaServiceImpl.consecharParcelas()`: mismo cambio.
- `PlotWidget.spriteDe(Cultivo)` → **borrar**, usar `cultivo.getSprite()`.
- `GameController.spriteDe(TipoCultivo)` → **borrar**.

### Fase 3 — Jerarquía `Animal` (1.5 h — la más invasiva)
- `Animal` → abstracta; `producir()`, `getSprite()`, `sonido()` abstractos; `recolectar()` concreto.
- Crear `Gallina`, `Vaca`.
- `TipoAnimal` → fábrica; **eliminar `desde()`**.
- `AnimalWidget.spriteDe(Animal)` → **borrar**, usar `animal.getSprite()`.
- `GameController.alimentar()`: el ternario `TipoAnimal.desde(animal) == VACA ? "Muge..." : "Cacarea..."` → `animal.sonido()`.
- `GameController.spriteDe(Animal)` y `spriteDe(TipoAnimal)` → **borrar**.

### Fase 4 — Bajar la regla de recolección al dominio (45 min)
- `AnimalServiceImpl.recolectarProducto()` pasa a delegar en `animal.recolectar()`.
- `GameController.recolectarUno()`: eliminar las dos líneas del parche (`setProducto(...)` / `setAlimentado(false)`); queda solo cobrar y narrar.
- Beneficio colateral: cierra la observación de SRP que hoy está anotada en el propio Javadoc del controlador.

### Fase 5 — Verificación (1 h)
- `mvn clean compile` sin warnings nuevos.
- Recorrido manual de los 11 casos de la sección 17 del enunciado, con capturas (sirven de entregable, ver punto 3 de la lista de prioridades).
- Verificar específicamente: guardar → salir → cargar, con animales y cultivos de ambos tipos, para confirmar que la serialización de las subclases funciona.
- `grep -ri "startsWith\|instanceof" src/main/java` → debe devolver **cero** resultados en lógica de tipos.

### Fase 6 — Documentación (45 min)
- Actualizar el diagrama UML con las 3 jerarquías (esto además cubre el entregable faltante del 1er parcial).
- Añadir Javadoc a las clases de `model/`, hoy sin un solo comentario.
- Corregir `Documentacion.md`, que describe la persistencia como GSON/JSON cuando el código usa serialización binaria.

**Esfuerzo total estimado:** ~6 h de trabajo efectivo.

---

## 4. Riesgos y mitigación

| # | Riesgo | Prob. | Impacto | Mitigación |
|---|---|---|---|---|
| R1 | `partida.dat` existente deja de cargar: los objetos serializados apuntan a `Cultivo`/`Animal` como clases concretas, que ya no lo serán → `InvalidClassException` | **Alta** | Medio | Borrar `partida.dat` en Fase 0. `GameController.cargar()` ya captura `IOException` (madre de `InvalidClassException`) y muestra mensaje, así que la app no revienta: verificarlo explícitamente en Fase 5 |
| R2 | Se rompe el build a mitad del refactor y el equipo queda bloqueado | Media | Alto | Rama aparte; fases independientes con build verde al cierre de cada una; empezar por `Producto` que es la de menor superficie |
| R3 | La jerarquía queda "decorativa" (subclases que solo cambian un string) y el profesor la cuestiona en la sustentación | Media | **Alto** | Al menos un método con comportamiento realmente distinto por subclase: `Maiz.calcularGanancia()` con bonus de maduración vs. `Trigo` con rinde fijo |
| R4 | Los enums `TipoAnimal`/`TipoCultivo` quedan como duplicado de las subclases y alguien pregunta por qué existen ambos | Media | Bajo | Respuesta preparada: los enums son **fábricas + catálogo de balance**; permiten construir el menú del mercado con `values()` sin que la vista conozca las clases concretas. Documentarlo en el Javadoc del enum |
| R5 | Se pierde el constructor sin argumentos y falla algo | Baja | Bajo | La serialización Java **no** exige constructor vacío en clases `Serializable`; aun así, mantenerlo en las subclases por consistencia con el modelo actual |
| R6 | Regresión visual: sprites en blanco tras mover `getSprite()` al modelo | Baja | Bajo | `Sprites.imagen()` ya lanza `IllegalStateException` con el nombre del recurso faltante — el fallo es ruidoso, no silencioso |

---

## 5. Criterios de aceptación

El punto se considera mitigado cuando:

- [x] Existen ≥ 2 clases abstractas en `model/` (`Cultivo`, `Animal`; idealmente también `Producto`).
- [x] Existen ≥ 4 subclases concretas (`Trigo`, `Maiz`, `Gallina`, `Vaca`).
- [x] Hay ≥ 3 métodos abstractos sobrescritos, y al menos uno con **lógica distinta**, no solo un valor distinto.
- [x] `grep -r "startsWith" src/main/java` no devuelve resultados usados para decidir tipo.
- [x] `TipoAnimal.desde()` ya no existe.
- [x] Ningún `spriteDe()` privado sobrevive en `view/` ni en `Controller/`.
- [x] El juego compila (`mvn clean compile` limpio) y el ciclo alimentar/recolectar/cosechar y la serialización de subclases (`ObjectOutputStream`/`ObjectInputStream`) se verificaron con una prueba manual fuera del build. Falta el recorrido manual con capturas de los 11 casos del enunciado (requiere sesión con display, no ejecutado en este entorno).
- [ ] El UML refleja las jerarquías nuevas (pendiente: `Documentacion.md` ya documenta las jerarquías en texto; falta actualizar/regenerar `Documentacion.pdf` con el diagrama).

---

## 6. Guion para la sustentación

Tres preguntas probables y su respuesta:

**"¿Dónde aplicaron herencia?"**
> Tres jerarquías en `model`: `Cultivo` → Trigo/Maíz, `Animal` → Gallina/Vaca, `Producto` → Huevo/Leche. Las superclases concentran el estado y el comportamiento común (`checkCosechar()`, `avanzarDias()`, `alimentar()`), las subclases aportan lo que varía.

**"¿Dónde hay polimorfismo real?"**
> En `GranjaServiceImpl.consecharParcelas()` iteramos `Parcela` sin saber qué cultivo tiene y llamamos `calcularGanancia()`: si es maíz aplica el bonus de maduración, si es trigo no. El servicio nunca pregunta el tipo. Igual con `animal.recolectar()`, que internamente llama al `producir()` de cada subclase.

**"¿Por qué son abstractas y no interfaces?"**
> Porque comparten **estado** (`diasTranscurridos`, `alimentado`) y comportamiento ya implementado, no solo un contrato. Las interfaces las reservamos para la capa de servicios, donde sí queremos solo contrato e inyección de dependencias.
