package com.dm3.decasportapp.db; // Paquete de las clases de base de datos

import androidx.room.ColumnInfo; // Nombre de la columna que viene de la consulta
import androidx.room.Embedded;   // Mete todas las columnas de una entidad dentro de este objeto

/**
 * Resultado de la consulta de la agenda: una visita junto con el nombre y el tipo del partner.
 * No es una tabla: Room lo rellena con el JOIN de visitas y clientes (ver VisitaDao).
 */
public class VisitaConCliente {

    @Embedded                              // Todas las columnas de la tabla visitas
    public Visita visita;                  // La visita

    @ColumnInfo(name = "nombre_cliente")   // Columna calculada en la consulta (c.nombre AS nombre_cliente)
    public String nombreCliente;           // Nombre del partner visitado

    @ColumnInfo(name = "tipo_cliente")     // Columna de clientes: 'POTENCIAL' o 'FIDELIZADO'
    public String tipoCliente;             // Tipo de partner
}
