package com.dm3.decasportapp; // Indica el paquete de la aplicación DecaSportApp.

import androidx.room.ColumnInfo; // Permite mapear cada atributo con el nombre exacto de columna en SQLite.
import androidx.room.Entity; // Marca la clase como entidad/tabla de Room.
import androidx.room.ForeignKey; // Permite definir la clave foránea hacia Delegacion.
import androidx.room.Index; // Permite crear índices y restricciones de unicidad.
import androidx.room.PrimaryKey; // Marca la clave primaria de la tabla.

@Entity( // Define la tabla "usuarios" en Room.
        tableName = "usuarios", // Nombre físico de la tabla en SQLite.
        foreignKeys = @ForeignKey( // Declara la relación con la tabla delegaciones.
                entity = Delegacion.class, // Entidad padre referenciada.
                parentColumns = "id_delegacion", // Columna clave en la tabla delegaciones.
                childColumns = "id_delegacion", // Columna foránea en la tabla usuarios.
                onDelete = ForeignKey.RESTRICT // Impide borrar una delegación si tiene usuarios asociados.
        ), // Cierra foreignKeys.
        indices = { // Lista de índices de la tabla usuarios.
                @Index("id_delegacion"), // Índice en id_delegacion para optimizar consultas y joins.
                @Index(value = {"username"}, unique = true) // Garantiza que username sea único.
        } // Cierra indices.
) // Cierra @Entity.
public class Usuario {
        @PrimaryKey(autoGenerate = true) // Clave primaria autoincremental.
        @ColumnInfo(name = "id_usuario") // Nombre de columna en SQLite.
        private int idUsuario; // Identificador único del usuario/comercial.

        @ColumnInfo(name = "id_delegacion") // Nombre de columna en SQLite.
        private int idDelegacion; // Identificador de la delegación a la que pertenece.

        @ColumnInfo(name = "nombre_completo") // Nombre de columna en SQLite.
        private String nombreCompleto; // Nombre completo del usuario.

        @ColumnInfo(name = "username") // Nombre de columna en SQLite.
        private String username; // Nombre de usuario para login/identificación.

        @ColumnInfo(name = "password_hash") // Nombre de columna en SQLite.
        private String passwordHash; // Hash de contraseña del usuario.

        @ColumnInfo(name = "email") // Nombre de columna en SQLite.
        private String email; // Correo electrónico (opcional).

        @ColumnInfo(name = "telefono") // Nombre de columna en SQLite.
        private String telefono; // Teléfono de contacto (opcional).

        @ColumnInfo(name = "activo") // Nombre de columna en SQLite.
        private int activo; // Estado del usuario: 1 activo, 0 inactivo.

        public Usuario(int idDelegacion, String nombreCompleto, String username, String passwordHash, String email, String telefono, int activo) { // Constructor sin idUsuario porque se autogenera.
                this.idDelegacion = idDelegacion; // Asigna idDelegacion.
                this.nombreCompleto = nombreCompleto; // Asigna nombreCompleto.
                this.username = username; // Asigna username.
                this.passwordHash = passwordHash; // Asigna passwordHash.
                this.email = email; // Asigna email.
                this.telefono = telefono; // Asigna telefono.
                this.activo = activo; // Asigna activo.
        } // Fin del constructor.

        public int getIdUsuario() { // Obtiene idUsuario.
                return idUsuario; // Devuelve idUsuario.
        } // Fin de getIdUsuario.

        public void setIdUsuario(int idUsuario) { // Establece idUsuario.
                this.idUsuario = idUsuario; // Asigna idUsuario.
        } // Fin de setIdUsuario.

        public int getIdDelegacion() { // Obtiene idDelegacion.
                return idDelegacion; // Devuelve idDelegacion.
        } // Fin de getIdDelegacion.

        public void setIdDelegacion(int idDelegacion) { // Establece idDelegacion.
                this.idDelegacion = idDelegacion; // Asigna idDelegacion.
        } // Fin de setIdDelegacion.

        public String getNombreCompleto() { // Obtiene nombreCompleto.
                return nombreCompleto; // Devuelve nombreCompleto.
        } // Fin de getNombreCompleto.

        public void setNombreCompleto(String nombreCompleto) { // Establece nombreCompleto.
                this.nombreCompleto = nombreCompleto; // Asigna nombreCompleto.
        } // Fin de setNombreCompleto.

        public String getUsername() { // Obtiene username.
                return username; // Devuelve username.
        } // Fin de getUsername.

        public void setUsername(String username) { // Establece username.
                this.username = username; // Asigna username.
        } // Fin de setUsername.

        public String getPasswordHash() { // Obtiene passwordHash.
                return passwordHash; // Devuelve passwordHash.
        } // Fin de setPasswordHash.

        public void setPasswordHash(String passwordHash) { // Establece passwordHash.
                this.passwordHash = passwordHash; // Asigna passwordHash.
        } // Fin de setPasswordHash.

        public String getEmail() { // Obtiene email.
                return email; // Devuelve email.
        } // Fin de setEmail.

        public void setEmail(String email) { // Establece email.
                this.email = email; // Asigna email.
        } // Fin de setEmail.

        public String getTelefono() { // Obtiene telefono.
                return telefono; // Devuelve telefono.
        } // Fin de setTelefono.

        public void setTelefono(String telefono) { // Establece telefono.
                this.telefono = telefono; // Asigna telefono.
        } // Fin de setTelefono.

        public int getActivo() { // Obtiene activo.
                return activo; // Devuelve activo.
        } // Fin de setActivo.

        public void setActivo(int activo) { // Establece activo.
                this.activo = activo; // Asigna activo.
        } // Fin de setActivo.
} // Fin de la clase Usuario.


