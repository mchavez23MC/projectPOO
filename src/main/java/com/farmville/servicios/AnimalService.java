package com.farmville.servicios;

import java.util.List;
import com.farmville.modelo.Producto;

/** Contrato para recolectar los productos generados por los animales. */
public interface AnimalService {
    List<Producto> recolectarProducto();
}
