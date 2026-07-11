package com.farmville.modelo;

import java.io.Serializable;
import com.farmville.servicios.ParcelaService;
import com.farmville.excepciones.ParcelaOcupadaException;
import com.farmville.excepciones.ParcelaVaciaException;
import com.farmville.excepciones.CultivoNoListoException;

/**
 * Terreno que el jugador compra y donde siembra un cultivo.
 * Implementa ParcelaService.
 */
public class Parcela implements ParcelaService, Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private double precio;
    private Cultivo cultivo;   // null si esta vacia

    public Parcela(String id, double precio) {
        this.id = id;
        this.precio = precio;
        this.cultivo = null;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public Cultivo getCultivo() {
        return cultivo;
    }

    public void setCultivo(Cultivo cultivo) {
        this.cultivo = cultivo;
    }

    @Override
    public boolean tieneCultivo() {
        return cultivo != null;
    }

    @Override
    public boolean puedeComprar(int monedas) {
        return monedas >= precio;
    }

    @Override
    public Parcela obtenerParcela() {
        return this;
    }

    @Override
    public void sembrarCultivo(Cultivo nuevo) throws ParcelaOcupadaException {
        if (cultivo != null) {
            throw new ParcelaOcupadaException("La parcela " + id + " ya tiene un cultivo.");
        }
        this.cultivo = nuevo;
    }

    @Override
    public Cultivo cosecharCultivo() throws ParcelaVaciaException, CultivoNoListoException {
        if (cultivo == null) {
            throw new ParcelaVaciaException("La parcela " + id + " esta vacia.");
        }
        if (!cultivo.checkCosechar()) {
            throw new CultivoNoListoException("El cultivo de la parcela " + id + " aun no esta listo.");
        }
        Cultivo cosechado = cultivo;
        cultivo = null;
        return cosechado;
    }

    @Override
    public Cultivo obtenerCultivo() {
        return cultivo;
    }
}
