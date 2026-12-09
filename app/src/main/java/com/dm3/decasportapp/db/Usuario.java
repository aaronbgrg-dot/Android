package com.dm3.decasportapp.db; // Paquete de la clase

import androidx.annotation.NonNull;   // Campo que nunca es null
import androidx.annotation.Nullable;  // Campo que puede ser null
import androidx.room.ColumnInfo;      // Para dar nombre propio a la columna
import androidx.room.Entity;          // Marca la clase como tabla
import androidx.room.ForeignKey;      // Para definir una clave foránea (relación con otra tabla)
import androidx.room.Index;           // Para crear índices
import androidx.room.PrimaryKey;      // Para marcar la clave primaria

import java.nio.charset.StandardCharsets; // Codificación de texto UTF-8, usada al convertir la contraseña a bytes
import java.security.MessageDigest;       // Clase de Java que calcula hashes (SHA-256, etc.)

@Entity(                                   // Esta clase es la tabla "usuarios"
        tableName = "usuarios",            // Nombre de la tabla en la base de datos
        foreignKeys = @ForeignKey(         // Relación: cada usuario pertenece a una delegación
                entity = Delegacion.class, // Tabla "padre" a la que apunta la relación
                parentColumns = "id_delegacion", // Columna de la tabla padre (delegaciones)
                childColumns = "id_delegacion",  // Columna de esta tabla (usuarios) que guarda ese valor
                onUpdate = ForeignKey.CASCADE,   // Si cambia el id de la delegación, se actualiza aquí también
                onDelete = ForeignKey.RESTRICT), // No deja borrar una delegación que aún tenga usuarios
        indices = {
                @Index(value = "username", unique = true), // El username no se puede repetir entre usuarios
                @Index(value = "id_delegacion")            // Índice para buscar más rápido por delegación
        })
public class Usuario { // Cada objeto Usuario es una fila de la tabla

    @PrimaryKey(autoGenerate = true)     // Clave primaria autogenerada
    @ColumnInfo(name = "id_usuario")     // Nombre de la columna en la base de datos
    public int idUsuario;                // Identificador único del usuario

    @ColumnInfo(name = "id_delegacion")  // Columna que guarda la delegación del usuario (clave foránea)
    public int idDelegacion;             // Id de la delegación a la que pertenece

    @NonNull                             // Obligatorio
    @ColumnInfo(name = "nombre_completo")// Columna nombre_completo
    public String nombreCompleto = "";   // Nombre que se muestra en pantalla (Xabier, Aaron...)

    @NonNull                             // Obligatorio
    public String username = "";         // Nombre con el que se hace login (xabier, aaron...)

    @NonNull                             // Obligatorio
    @ColumnInfo(name = "password_hash")  // Columna password_hash
    public String passwordHash = "";     // Contraseña ya convertida en hash: nunca se guarda en texto plano

    @Nullable                            // Opcional
    public String email;                 // Correo del usuario

    @Nullable                            // Opcional
    public String telefono;              // Teléfono del usuario

    @ColumnInfo(defaultValue = "1")      // Valor por defecto 1 en la base de datos
    public int activo = 1;               // 1 = usuario activo (puede entrar), 0 = desactivado

    /** SHA-256 en hexadecimal. Se usa al guardar y al comprobar la contraseña. */
    public static String hash(String password) { // Método estático: se llama como Usuario.hash("1234") sin crear objeto
        try {                                    // Calcular el hash puede lanzar excepciones, por eso el try
            byte[] d = MessageDigest.getInstance("SHA-256")      // Pide a Java el algoritmo SHA-256
                    .digest(password.getBytes(StandardCharsets.UTF_8)); // Convierte el texto a bytes y calcula el hash (32 bytes)
            StringBuilder sb = new StringBuilder();              // Aquí se irá construyendo el texto resultante
            for (byte b : d) sb.append(String.format("%02x", b));// Cada byte se pasa a 2 caracteres hexadecimales (ej: 0a, ff)
            return sb.toString();                                // Devuelve el hash como texto de 64 caracteres
        } catch (Exception e) {                                  // Si el algoritmo no existiera (no pasa en Android)
            throw new RuntimeException(e);                       // Se relanza como error en tiempo de ejecución
        }
    }
}
