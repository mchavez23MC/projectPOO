package org.uees.model;

public class Animal {
    private String nombre;
    private Producto producto;
    private boolean alimentado;


    public Animal() {
    }

    public Animal(String nombre, Producto producto, boolean alimentado, Cultivo cultivo) {
        this.nombre = nombre;
        this.producto = producto;
        this.alimentado = alimentado;

    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public boolean isAlimentado() {
        return alimentado;
    }

    public void setAlimentado(boolean alimentado) {
        this.alimentado = alimentado;
    }
}
