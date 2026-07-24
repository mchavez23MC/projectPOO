package org.uees.model;

public class Producto {
    private String nombre;
    private int precioVenta;

    public Producto() {
    }

    public Producto(String nombre, int precioVenta) {
        this.nombre = nombre;
        this.precioVenta = precioVenta;
    }


    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(int precioVenta) {
        this.precioVenta = precioVenta;
    }
}
