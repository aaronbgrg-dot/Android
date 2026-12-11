package com.dm3.decasportapp.db; // Paquete de las clases de base de datos

import androidx.room.Dao;                    // Marca la interfaz como DAO de Room
import androidx.room.Insert;                 // Permite insertar registros
import androidx.room.OnConflictStrategy;     // Qué hacer si el registro ya existe
import androidx.room.Query;                  // Permite escribir consultas SQL

import java.util.List; // Listas de productos

@Dao // Room genera la implementación al compilar
public interface ProductoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE) // Si el artículo ya existe, lo sustituye por la versión nueva
    void insertarVarios(List<Producto> productos);   // Guarda de golpe todos los artículos descargados de la API

    @Query("DELETE FROM productos WHERE id_delegacion = :idDelegacion") // Borra el catálogo guardado de esa delegación
    void borrarPorDelegacion(int idDelegacion);                         // Se usa antes de guardar el catálogo nuevo (así desaparecen los artículos retirados)

    @Query("SELECT * FROM productos WHERE id_delegacion = :idDelegacion ORDER BY nombre ASC") // Catálogo de la delegación ordenado por nombre
    List<Producto> obtenerPorDelegacion(int idDelegacion);                                    // Lectura local (SQLite), sin necesidad de red
}
