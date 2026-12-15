package com.dm3.decasportapp.db; // Paquete de las clases de base de datos

import androidx.annotation.NonNull;   // Indica que un campo nunca puede ser null
import androidx.annotation.Nullable;  // Indica que un campo SÍ puede ser null
import androidx.room.ColumnInfo;      // Permite poner a una columna un nombre distinto al del atributo Java
import androidx.room.Entity;          // Marca la clase como una tabla de Room
import androidx.room.ForeignKey;      // Permite declarar relaciones con otras tablas
import androidx.room.Index;           // Permite crear índices para que las búsquedas sean más rápidas
import androidx.room.PrimaryKey;      // Marca el atributo que es la clave primaria

/**
 * Tabla "visitas": cada fila es una visita de la agenda de un comercial a un partner
 * (un partner fidelizado o un posible nuevo socio de la tabla clientes).
 */
@Entity(
        tableName = "visitas", // Nombre de la tabla en SQLite
        foreignKeys = @ForeignKey(          // Relación con la tabla clientes
                entity = Cliente.class,     // Tabla padre: clientes
                parentColumns = "id_cliente", // Columna clave en clientes
                childColumns = "id_cliente",  // Columna que apunta a clientes en visitas
                onDelete = ForeignKey.CASCADE // Si se borra un partner, se borran también sus visitas
        ),
        indices = {
                @Index("id_usuario"), // Índice para buscar rápido las visitas de un comercial
                @Index("id_cliente")  // Índice para buscar rápido las visitas de un partner
        }
)
public class Visita { // Cada objeto Visita representa una fila de la tabla

    // Estados posibles de una visita
    public static final String ESTADO_PENDIENTE = "PENDIENTE"; // Visita programada que aún no se ha hecho
    public static final String ESTADO_REALIZADA = "REALIZADA"; // Visita ya hecha

    @PrimaryKey(autoGenerate = true)  // Clave primaria autoincremental (1, 2, 3...)
    @ColumnInfo(name = "id_visita")   // Nombre de la columna en SQLite
    public int idVisita;              // Identificador único de la visita

    @ColumnInfo(name = "id_usuario")  // Columna id_usuario
    public int idUsuario;             // Comercial que tiene la visita en su agenda

    @ColumnInfo(name = "id_cliente")  // Columna id_cliente
    public int idCliente;             // Partner al que se visita

    @NonNull                          // Obligatoria
    public String fecha = "";         // Fecha de la visita en formato yyyy-MM-dd (así se ordena bien como texto)

    @NonNull                          // Obligatoria
    public String hora = "";          // Hora de la visita en formato HH:mm

    @Nullable                         // Opcional
    public String notas;              // Motivo o notas de la visita

    @NonNull                          // Obligatoria
    public String estado = ESTADO_PENDIENTE; // PENDIENTE o REALIZADA
}
