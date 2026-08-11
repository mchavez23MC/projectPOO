package org.uees.service.impl;

import org.uees.model.Animal;
import org.uees.model.Producto;
import org.uees.service.AnimalService;

import java.util.List;

public class AnimalServiceImpl implements AnimalService {

    @Override
    public void alimentarAnimal(Animal animal) {
        animal.alimentar();
    }

    @Override
    public Producto recolectarProducto(Animal animal) {
        return animal.recolectar();
    }

}
