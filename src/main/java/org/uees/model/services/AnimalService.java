package org.uees.model.services;

import org.uees.model.Animal;
import org.uees.model.Producto;

import java.util.List;

public interface AnimalService {
    void alimentarAnimal(Animal animal);
    Producto recolectarProducto(Animal animal);
}
