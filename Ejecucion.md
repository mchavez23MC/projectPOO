# Manual de Ejecución - Proyecto POO (FarmVille)

## 1. Requisitos Previos
Para poder compilar y ejecutar correctamente este proyecto necesitas:
- **Java Development Kit (JDK)** versión 21 o superior (configurado en las propiedades del `pom.xml`).
- **Apache Maven** instalado para la gestión de dependencias y la construcción del proyecto.

## 2. Compilación y Ejecución

El proyecto utiliza `javafx-maven-plugin`, lo que facilita en gran medida su ejecución desde la línea de comandos sin tener que configurar módulos de Java manualmente.

### Opción 1: Usando la Terminal (Recomendado)
1. Abre tu terminal.
2. Navega hasta el directorio raíz del proyecto (donde se ubica el archivo `pom.xml`).
3. Ejecuta el siguiente comando para limpiar las compilaciones previas y descargar las dependencias:
   ```bash
   mvn clean install
   ```
4. Una vez terminado con éxito, inicia la aplicación mediante el plugin de JavaFX:
   ```bash
   mvn javafx:run
   ```

### Opción 2: Usando un Entorno de Desarrollo (IDE)
1. Abre tu IDE favorito (IntelliJ IDEA, Eclipse, VSCode, etc.).
2. Selecciona la opción para **importar un proyecto Maven** y selecciona el archivo `pom.xml` del proyecto.
3. Permite que el IDE indexe y descargue todas las dependencias necesarias (`gson`, `atlantafx-base`, `javafx-controls`).
4. Ve al archivo de inicio, ubicado en `src/main/java/org/uees/Main.java` (o alternativamente `Launcher.java`).
5. Ejecuta la clase presionando sobre el icono de "Play" o haciendo clic derecho y seleccionando **Run**.

## 3. Solución de Problemas y Notas
- **Permisos de escritura:** La aplicación guardará el progreso de la partida en el directorio local, asegúrate de tener permisos de escritura.
- **Módulos de JavaFX:** Si utilizas la opción de IDE y encuentras errores de que "faltan los módulos de JavaFX", asegúrate de ejecutarlo desde `Launcher.java` (si lo hay) o usar la configuración de Maven (`mvn javafx:run`), ya que esta se encarga de resolver los módulos automáticamente en Java 21+.
