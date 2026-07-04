package org.uees.service;

import org.uees.model.Animal;
import org.uees.model.Producto;

import java.util.List;

public interface AnimalService {
    void alimentarAnimal(Animal animal);
    Producto recolectarProducto(Animal animal);
}
