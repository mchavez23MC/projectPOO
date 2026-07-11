package com.farmville.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.farmville.servicios.GranjaService;
import com.farmville.servicios.AnimalService;

/**
 * Clase central del sistema. Compone parcelas, animales y el tiempo,
 * y agrega al jugador. Implementa GranjaService y AnimalService.
 */
public class Granja implements GranjaService, AnimalService, Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private List<Parcela> parcelas;
    private List<Animal> animales;
    private Jugador jugador;
    private Tiempo tiempo;

    public Granja(String nombre, Jugador jugador) {
        this.nombre = nombre;
        this.jugador = jugador;
        this.parcelas = new ArrayList<>();
        this.animales = new ArrayList<>();
        this.tiempo = new Tiempo();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<Parcela> getParcelas() {
        return parcelas;
    }

    /** Anade una parcela a la granja (nombre segun UML: setParcela). */
    public void setParcela(Parcela parcela) {
        parcelas.add(parcela);
    }

    public List<Animal> getAnimales() {
        return animales;
    }

    /** Anade un animal a la granja (nombre segun UML: setAnimales). */
    public void setAnimales(Animal animal) {
        animales.add(animal);
    }

    public Jugador getJugador() {
        return jugador;
    }

    public void setJugador(Jugador jugador) {
        this.jugador = jugador;
    }

    public Tiempo getTiempo() {
        return tiempo;
    }

    public void setTiempo(Tiempo tiempo) {
        this.tiempo = tiempo;
    }

    // ---------------- GranjaService ----------------

    /** Cosecha todas las parcelas que esten listas y acredita las monedas. */
    @Override
    public void cosecharParcelas() {
        for (Parcela p : parcelas) {
            Cultivo c = p.getCultivo();
            if (c != null && c.checkCosechar()) {
                jugador.darMonedas(c.cosechar());
                p.setCultivo(null);
            }
        }
    }

    @Override
    public void agregarAnimal(Animal animal) {
        animales.add(animal);
    }

    @Override
    public List<Animal> obtenerAnimales() {
        return animales;
    }

    /** Construye un resumen textual del estado de la granja. */
    @Override
    public String consultarEstado() {
        StringBuilder sb = new StringBuilder();
        sb.append("Granja \"").append(nombre).append("\" - Dia ").append(tiempo.getDias())
          .append(" - Monedas: ").append(jugador.obtenerMonedas()).append("\n");
        sb.append("Parcelas:\n");
        if (parcelas.isEmpty()) {
            sb.append("  (sin parcelas)\n");
        }
        for (int i = 0; i < parcelas.size(); i++) {
            Parcela p = parcelas.get(i);
            Cultivo c = p.getCultivo();
            String estado;
            if (c == null) {
                estado = "Vacia";
            } else if (c.checkCosechar()) {
                estado = c.getNombre() + " (Listo para cosechar)";
            } else {
                estado = c.getNombre() + " (" + c.getDiasTranscurridos() + "/" + c.getDiasCosecha() + " dias)";
            }
            sb.append("  ").append(i + 1).append(". ").append(estado).append("\n");
        }
        sb.append("Animales:\n");
        if (animales.isEmpty()) {
            sb.append("  (sin animales)\n");
        }
        for (int i = 0; i < animales.size(); i++) {
            Animal a = animales.get(i);
            String estado;
            if (a.tieneProducto()) {
                estado = "Producto listo";
            } else if (a.estaAlimentado()) {
                estado = "Alimentada";
            } else {
                estado = "Sin alimentar";
            }
            sb.append("  ").append(i + 1).append(". ").append(a.getNombre())
              .append(" (").append(estado).append(")\n");
        }
        return sb.toString();
    }

    /** Avanza un dia: crecen los cultivos y los animales alimentados producen. */
    @Override
    public void avanzarTiempo() {
        tiempo.adelantarTiempo();
        for (Parcela p : parcelas) {
            Cultivo c = p.getCultivo();
            if (c != null) {
                c.avanzarDia();
            }
        }
        for (Animal a : animales) {
            a.generarProducto();
        }
    }

    // ---------------- AnimalService ----------------

    /** Recolecta los productos de los animales listos y los vende automaticamente. */
    @Override
    public List<Producto> recolectarProducto() {
        List<Producto> recolectados = new ArrayList<>();
        for (Animal a : animales) {
            if (a.tieneProducto()) {
                Producto p = a.recolectar();
                jugador.darMonedas(p.vender());
                recolectados.add(p);
            }
        }
        return recolectados;
    }
}
