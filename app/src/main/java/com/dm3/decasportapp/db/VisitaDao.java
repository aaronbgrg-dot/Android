package com.dm3.decasportapp.db; // Paquete de las clases de base de datos

import androidx.room.Dao;    // Marca la interfaz como DAO de Room
import androidx.room.Delete; // Borrar filas
import androidx.room.Insert; // Insertar filas
import androidx.room.Query;  // Consultas SQL comprobadas por Room al compilar
import androidx.room.Update; // Actualizar filas

import java.util.List; // Para devolver listas de visitas

/** Operaciones sobre la tabla visitas (agenda del comercial). */
@Dao
public interface VisitaDao {

    @Insert                    // Inserta una visita nueva
    long insertar(Visita visita); // Devuelve el id generado

    @Update                    // Actualiza una visita (por ejemplo, para marcarla como realizada)
    void actualizar(Visita visita);

    @Delete                    // Borra una visita
    void eliminar(Visita visita);

    /**
     * Visitas de un comercial entre dos fechas (ambas incluidas), con el nombre y el tipo del partner.
     * Las fechas van en formato yyyy-MM-dd, así que se pueden comparar como texto.
     * Ordena por fecha y hora para que la agenda salga en orden.
     */
    @Query("SELECT v.*, c.nombre AS nombre_cliente, c.tipo_cliente AS tipo_cliente " +
            "FROM visitas v INNER JOIN clientes c ON v.id_cliente = c.id_cliente " +
            "WHERE v.id_usuario = :idUsuario AND v.fecha BETWEEN :desde AND :hasta " +
            "ORDER BY v.fecha ASC, v.hora ASC")
    List<VisitaConCliente> obtenerEntreFechas(int idUsuario, String desde, String hasta);
}
