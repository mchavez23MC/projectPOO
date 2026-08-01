package org.uees.Controller;

import org.uees.model.*;
import org.uees.repository.adapter.JsonRepo;
import org.uees.service.AnimalService;
import org.uees.service.GranjaService;
import org.uees.service.JugadorService;
import org.uees.service.ParcelaService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class JugadorController {
    private final JugadorService jugadorServi;
    private final GranjaService granjaServi;
    private final ParcelaService parcelaServi;
    private final AnimalService animalServi;
    private final JsonRepo repoJson;

    public JugadorController(JugadorService jugadorServi, GranjaService granjaServi, ParcelaService parcelaServi, AnimalService animalServi, JsonRepo repoJson) {
        this.jugadorServi = jugadorServi;
        this.granjaServi = granjaServi;
        this.parcelaServi = parcelaServi;
        this.animalServi = animalServi;
        this.repoJson = repoJson;
    }

    public void sembrarCultivo(Cultivo cultivo, Granja granja, String idParcela){
        List<Parcela> listaParcela = granjaServi.obtenerParcelas(granja);
        for (Parcela parcela: listaParcela){
            if( parcela.getId().equalsIgnoreCase(idParcela)){
                if (!parcela.tieneCultivo()){
                    parcelaServi.sembrarCultivo(cultivo, parcela);
                }
                return;
            }
        }
    }

    public void alimentarAnimal(String nombre, Granja granja){
        List<Animal> listAnimales = granjaServi.obtenerAnimales(granja);
        for( Animal animal: listAnimales){
            if( animal.getNombre().equalsIgnoreCase(nombre)){
                animalServi.alimentarAnimal(animal);
                return;
            }
        }
    }

    public void cosecharParcela(Granja granja){
        granjaServi.consecharParcelas(granja);
    }

    public int verMonedas( Granja granja){
        int monedas = jugadorServi.obtenerMonedas(granja.getJugador());
        return monedas;
    }

    public void avanzarTiempo(Granja granja, int dias){
        granjaServi.avanzarTiempo(granja, dias);
    }

    public void agregarAnimal(Animal animalComprado, Granja granja){
        granjaServi.agregarAnimal(granja, animalComprado);
    }

    public List<Producto> recolectarProductos(Granja granja){
        List<Animal> listaAnimales = granjaServi.obtenerAnimales(granja);
        List<Producto> listaProductos = new ArrayList<>();
        for (Animal animal : listaAnimales){
            Producto productoRecolectado = animalServi.recolectarProducto(animal);
            if (productoRecolectado != null){
                listaProductos.add(productoRecolectado);
                jugadorServi.darMonedas(productoRecolectado.getPrecioVenta(), granja.getJugador());
            }
        }
        return listaProductos;
    }

    public void guardarPartida(Granja granja) throws IOException {
        repoJson.save(granja);
    }

    public Granja cargarPartida() throws IOException, ClassNotFoundException {
        return repoJson.load();
    }
}
