package com.dm3.decasportapp.db; // Paquete donde vive la clase: la carpeta "db" dentro de com.dm3.decasportapp

import androidx.annotation.NonNull;   // Anotación para indicar que un campo nunca puede ser null
import androidx.annotation.Nullable;  // Anotación para indicar que un campo SÍ puede ser null
import androidx.room.ColumnInfo;      // Permite poner a una columna un nombre distinto al del atributo Java
import androidx.room.Entity;          // Marca la clase como una tabla de Room
import androidx.room.Index;           // Permite crear índices (por ejemplo, para que un valor sea único)
import androidx.room.PrimaryKey;      // Marca el atributo que es la clave primaria

// @Entity convierte esta clase en la tabla "delegaciones" de la base de datos.
// indices = ... crea un índice UNIQUE sobre "nombre": no puede haber dos delegaciones con el mismo nombre.
@Entity(tableName = "delegaciones", indices = {@Index(value = "nombre", unique = true)})
public class Delegacion { // Cada objeto Delegacion representa una fila de la tabla

    @PrimaryKey(autoGenerate = true)      // Clave primaria; Room le asigna 1, 2, 3... automáticamente (AUTOINCREMENT)
    @ColumnInfo(name = "id_delegacion")   // La columna se llamará id_delegacion (el atributo Java se llama idDelegacion)
    public int idDelegacion;              // Identificador único de la delegación

    @NonNull                              // Columna NOT NULL: obligatoria
    public String nombre = "";            // Nombre de la delegación (la columna se llama igual: nombre)

    @NonNull                              // Obligatoria
    public String direccion = "";         // Dirección postal

    @NonNull                              // Obligatoria
    public String telefono = "";          // Teléfono de contacto

    @NonNull                              // Obligatoria
    public String email = "";             // Correo electrónico de la delegación

    @Nullable                             // Opcional: puede quedar sin valor (NULL)
    public Double latitud;                // Coordenada GPS de latitud. Es Double (con mayúscula) para poder valer null

    @Nullable                             // Opcional
    public Double longitud;               // Coordenada GPS de longitud

    @Nullable                             // Opcional
    @ColumnInfo(name = "logo_url")        // Columna logo_url en la base de datos
    public String logoUrl;                // Dirección web del logo de la delegación
}
