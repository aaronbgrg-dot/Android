package com.dm3.decasportapp.db;

import androidx.room.Dao;
import androidx.room.Query;

@Dao
public interface DelegacionDao {

    /** Devuelve la delegación por su id (nombre y email de la delegación). */
    @Query("SELECT * FROM delegaciones WHERE id_delegacion = :idDelegacion LIMIT 1")
    Delegacion obtenerPorId(int idDelegacion);
}