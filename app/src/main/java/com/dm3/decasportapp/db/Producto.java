package com.dm3.decasportapp.db; // Paquete de las clases de base de datos

import androidx.room.ColumnInfo; // Para dar nombre exacto a cada columna de SQLite
import androidx.room.Entity;     // Marca la clase como tabla de Room
import androidx.room.Index;      // Permite crear índices

/**
 * Artículo del catálogo. Esta misma clase sirve para dos cosas:
 *  - Entidad de Room: fila de la tabla "productos" (copia local en SQLite).
 *  - Objeto en el que CatalogoApi guarda cada elemento del JSON que devuelve la API REST.
 * Los nombres de las columnas / claves JSON son los de la tabla productos de BBDD.db.
 */
@Entity( // Tabla "productos" de Room
        tableName = "productos", // Nombre de la tabla en SQLite
        primaryKeys = {"id_producto", "id_delegacion"}, // Clave compuesta: el mismo artículo puede estar en el catálogo de varias delegaciones
        indices = {@Index("id_delegacion")} // Índice para buscar rápido el catálogo de una delegación
)
public class Producto { // Cada objeto Producto es un artículo (una fila)

    @ColumnInfo(name = "id_producto")        // Columna en SQLite
    private int idProducto;                  // Identificador del artículo (viene de la API)

    @ColumnInfo(name = "id_delegacion")      // Columna en SQLite
    private int idDelegacion;                // Delegación a la que pertenece este catálogo (la fija la app al guardar)

    @ColumnInfo(name = "id_categoria")       // Columna en SQLite
    private int idCategoria;                 // Categoría del artículo

    @ColumnInfo(name = "codigo")             // Columna en SQLite
    private String codigo;                   // Código del artículo (ej. BAL-001)

    @ColumnInfo(name = "nombre")             // Columna en SQLite
    private String nombre;                   // Nombre del artículo

    @ColumnInfo(name = "imagen_url")         // Columna en SQLite
    private String imagenUrl;                // Dirección web de la imagen (puede ser null)

    @ColumnInfo(name = "precio_venta")       // Columna en SQLite
    private double precioVenta;              // Precio de venta en euros

    @ColumnInfo(name = "stock_inicio_semana")// Columna en SQLite
    private int stockInicioSemana;           // Existencias a principio de semana

    @ColumnInfo(name = "fecha_actualizacion_semana") // Columna en SQLite
    private String fechaActualizacionSemana;         // Fecha de la última actualización semanal (texto yyyy-MM-dd)

    public Producto() { // Constructor vacío: lo necesita Room para crear el objeto
    }

    public int getIdProducto() { return idProducto; }                                  // Devuelve idProducto
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }        // Asigna idProducto

    public int getIdDelegacion() { return idDelegacion; }                              // Devuelve idDelegacion
    public void setIdDelegacion(int idDelegacion) { this.idDelegacion = idDelegacion; } // Asigna idDelegacion

    public int getIdCategoria() { return idCategoria; }                                // Devuelve idCategoria
    public void setIdCategoria(int idCategoria) { this.idCategoria = idCategoria; }    // Asigna idCategoria

    public String getCodigo() { return codigo; }                                       // Devuelve codigo
    public void setCodigo(String codigo) { this.codigo = codigo; }                     // Asigna codigo

    public String getNombre() { return nombre; }                                       // Devuelve nombre
    public void setNombre(String nombre) { this.nombre = nombre; }                     // Asigna nombre

    public String getImagenUrl() { return imagenUrl; }                                 // Devuelve imagenUrl
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }         // Asigna imagenUrl

    public double getPrecioVenta() { return precioVenta; }                             // Devuelve precioVenta
    public void setPrecioVenta(double precioVenta) { this.precioVenta = precioVenta; } // Asigna precioVenta

    public int getStockInicioSemana() { return stockInicioSemana; }                    // Devuelve stockInicioSemana
    public void setStockInicioSemana(int stockInicioSemana) { this.stockInicioSemana = stockInicioSemana; } // Asigna stockInicioSemana

    public String getFechaActualizacionSemana() { return fechaActualizacionSemana; }   // Devuelve fechaActualizacionSemana
    public void setFechaActualizacionSemana(String fechaActualizacionSemana) { this.fechaActualizacionSemana = fechaActualizacionSemana; } // Asigna fechaActualizacionSemana
}
