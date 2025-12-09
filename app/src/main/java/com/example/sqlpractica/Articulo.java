package com.example.sqlpractica;

import java.io.Serializable;

public class Articulo implements Serializable {

    String codigo;
    String descripcion;
    String precio;
    byte[] imagen;

    public String getPrecio() {
        return precio;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public byte[] getImagen() {
        return imagen;
    }

    public Articulo(String codigo, String descripcion, String precio, byte[] imagen) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.precio = precio;
        this.imagen = imagen;
    }

    public Articulo(String codigo, String descripcion, String precio) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.precio = precio;
    }

    @Override
    public String toString() {
        return descripcion + " - $" + precio;
    }
}
