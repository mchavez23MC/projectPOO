package org.uees.service;

import org.uees.model.Animal;
import org.uees.model.Producto;
import org.uees.model.services.AnimalService;

import java.util.List;

public class AnimalServiceImpl implements AnimalService {
    @Override
    public void alimentarAnimal(Animal animal) {
        animal.setAlimentado(true);
    }

    @Override
    public Producto recolectarProducto(Animal animal) {
        if(animal.isAlimentado()){
            Producto producto= animal.getProducto();
            animal.setProducto(null);
            return producto;
        }
        return null;
    }


}
