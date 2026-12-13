package com.dm3.decasportapp.db; // Paquete de la interfaz

import androidx.room.Dao;   // Marca la interfaz como DAO (Data Access Object): donde se definen las consultas
import androidx.room.Query; // Permite escribir una consulta SQL sobre un método

@Dao // Room generará automáticamente el código que implementa esta interfaz
public interface UsuarioDao {

    /** Devuelve el usuario si credenciales correctas y está activo; si no, null. */
    @Query("SELECT * FROM usuarios " +                   // Selecciona todas las columnas de la tabla usuarios...
            "WHERE username = :username AND password_hash = :passwordHash AND activo = 1 " + // ...cuyo username y hash coincidan y esté activo. :nombre enlaza con el parámetro del método
            "LIMIT 1")                                    // Como mucho una fila
    Usuario login(String username, String passwordHash); // Devuelve el Usuario encontrado o null si no hay coincidencia

    /** Devuelve el comercial por su id (para escribir su nombre en el pedido). */
    @Query("SELECT * FROM usuarios WHERE id_usuario = :idUsuario LIMIT 1")
    Usuario obtenerPorId(int idUsuario);
}
