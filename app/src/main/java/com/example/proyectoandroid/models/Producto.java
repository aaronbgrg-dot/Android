package com.example.proyectoandroid.models;
public class Producto {

    private int idProducto;
    private int idCategoria;
    private String codigo;
    private String nombre;
    private String imagenUrl;
    private double precioVenta;
    private int stockInicioSemana;
    private String nombreCategoria;

    public Producto(int idProducto, int idCategoria, String codigo,
                    String nombre, String imagenUrl, double precioVenta,
                    int stockInicioSemana, String nombreCategoria) {

        this.idProducto = idProducto;
        this.idCategoria = idCategoria;
        this.codigo = codigo;
        this.nombre = nombre;
        this.imagenUrl = imagenUrl;
        this.precioVenta = precioVenta;
        this.stockInicioSemana = stockInicioSemana;
        this.nombreCategoria = nombreCategoria;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public double getPrecioVenta() {
        return precioVenta;
    }

    public int getStockInicioSemana() {
        return stockInicioSemana;
    }

    public String getNombreCategoria() {
        return nombreCategoria;
    }
}
