package com.dm3.decasportapp.db; // Indica el paquete principal de DecaSportApp.

import androidx.room.Dao; // Marca la interfaz como un DAO de Room.
import androidx.room.Delete; // Permite eliminar registros de la tabla.
import androidx.room.Insert; // Permite insertar uno o varios registros.
import androidx.room.OnConflictStrategy; // Define qué hacer si hay conflicto al insertar.
import androidx.room.Query; // Permite escribir consultas SQL verificadas por Room.
import androidx.room.Update; // Permite actualizar registros existentes.

import java.util.List; // Importa List para devolver colecciones de clientes.
// Añade este import arriba junto a los demás imports de androidx.room:
import androidx.room.Update; // Indica a Room que un método actualiza una fila existente.
@Dao // Declara la interfaz como Data Access Object para la tabla clientes.
public interface ClienteDao { // Interfaz pública: Room genera la implementación al compilar.

    @Insert(onConflict = OnConflictStrategy.REPLACE) // Inserta un partner o reemplaza si ya existe el id_cliente.
    long insertar(Cliente cliente); // Devuelve el id generado o afectado.

    @Insert(onConflict = OnConflictStrategy.REPLACE) // Inserta una lista completa (útil al sincronizar desde la API REST).
    void insertarVarios(List<Cliente> clientes); // Guarda varios partners de una vez.

    @Update // Actualiza un partner existente (para el botón de editar de la tarjeta).
    void actualizar(Cliente cliente); // Modifica el registro en SQLite.

    @Delete // Elimina un partner (para el botón de borrar de la tarjeta).
    void eliminar(Cliente cliente); // Borra el registro indicado.

    @Query("SELECT * FROM clientes ORDER BY nombre ASC") // Obtiene todos los partners ordenados por nombre.
    List<Cliente> obtenerTodos(); // Devuelve la lista completa para el listado.

    @Query("SELECT * FROM clientes WHERE id_usuario = :idUsuario ORDER BY nombre ASC") // Filtra los partners de un comercial concreto.
    List<Cliente> obtenerPorUsuario(int idUsuario); // Devuelve los partners asociados a ese usuario.

    @Query("SELECT * FROM clientes WHERE nombre LIKE '%' || :texto || '%' OR direccion LIKE '%' || :texto || '%' ORDER BY nombre ASC") // Busca por nombre o dirección/localidad.
    List<Cliente> buscarPorNombreODireccion(String texto); // Devuelve las coincidencias para el buscador de la pantalla.

    @Query("SELECT * FROM clientes WHERE id_cliente = :idCliente LIMIT 1") // Busca un partner concreto por su id.
    Cliente obtenerPorId(int idCliente); // Devuelve el cliente encontrado o null si no existe.

    @Query( // Filtra los partners del comercial conectado por nombre y/o localidad/dirección.
            "SELECT * FROM clientes " + // Selecciona registros de la tabla clientes.
                    "WHERE id_usuario = :idUsuario " + // Solo los partners asignados al comercial indicado.
                    "AND (:nombre = '' OR nombre LIKE '%' || :nombre || '%') " + // Filtra por nombre si se escribe algo.
                    "AND (:localidad = '' OR :localidad = 'Todas' OR direccion LIKE '%' || :localidad || '%') " + // Filtra por localidad si no está en 'Todas'.
                    "ORDER BY nombre ASC" // Ordena alfabéticamente por nombre.
    ) // Cierra @Query.
    List<Cliente> filtrarMisPartners(int idUsuario, String nombre, String localidad); // Devuelve solo los partners del comercial que cumplan los filtros.
} // Fin de la interfaz ClienteDao.