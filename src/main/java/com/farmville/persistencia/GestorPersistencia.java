package com.farmville.persistencia;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import com.farmville.modelo.Granja;

/**
 * Persistencia de la partida mediante serializacion de objetos.
 * Guarda y carga el estado completo de la Granja en un archivo .dat.
 */
public class GestorPersistencia {

    public static final String ARCHIVO = "partida.dat";

    /** Guarda la granja en disco. */
    public void guardar(Granja granja, String ruta) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(ruta))) {
            out.writeObject(granja);
        }
    }

    /** Carga una granja previamente guardada. */
    public Granja cargar(String ruta) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(ruta))) {
            return (Granja) in.readObject();
        }
    }
}
