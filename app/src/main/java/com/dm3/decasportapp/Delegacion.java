package com.dm3.decasportapp; // Indica el paquete de la aplicación DecaSportApp.

import androidx.room.ColumnInfo; // Importa ColumnInfo para asignar nombres exactos a las columnas en SQLite.
import androidx.room.Entity; // Importa Entity para indicar que esta clase representa una tabla en Room.
import androidx.room.Index; // Importa Index para definir restricciones o índices en la tabla.
import androidx.room.PrimaryKey; // Importa PrimaryKey para marcar la clave primaria.

@Entity( // Declara la entidad vinculada a la tabla "delegaciones".
        tableName = "delegaciones", // Nombre físico de la tabla en SQLite.
        indices = { // Lista de índices de la tabla delegaciones.
                @Index(value = {"nombre"}, unique = true) // Aplica la restricción UNIQUE sobre la columna nombre.
        } // Cierra la lista de índices.
) // Cierra la anotación @Entity.
public class Delegacion { // Declara la clase pública Delegacion.

    @PrimaryKey(autoGenerate = true) // Marca id_delegacion como clave primaria autoincremental.
    @ColumnInfo(name = "id_delegacion") // Nombre exacto de la columna en SQLite.
    private long idDelegacion; // Identificador único de la delegación provincial.

    @ColumnInfo(name = "nombre") // Nombre exacto de la columna "nombre".
    private String nombre; // Nombre único de la delegación.

    @ColumnInfo(name = "direccion") // Nombre exacto de la columna "direccion".
    private String direccion; // Dirección postal de la delegación.

    @ColumnInfo(name = "telefono") // Nombre exacto de la columna "telefono".
    private String telefono; // Teléfono de contacto de la delegación.

    @ColumnInfo(name = "email") // Nombre exacto de la columna "email".
    private String email; // Correo electrónico de la delegación.

    @ColumnInfo(name = "latitud") // Nombre exacto de la columna "latitud".
    private Double latitud; // Latitud geográfica (puede ser null si no se informa).

    @ColumnInfo(name = "longitud") // Nombre exacto de la columna "longitud".
    private Double longitud; // Longitud geográfica (puede ser null si no se informa).

    @ColumnInfo(name = "logo_url") // Nombre exacto de la columna "logo_url".
    private String logoUrl; // Ruta o URL del logotipo de la delegación (puede ser null).

    public Delegacion(String nombre, String direccion, String telefono, String email, Double latitud, Double longitud, String logoUrl) { // Constructor sin idDelegacion porque es autoincremental.
        this.nombre = nombre; // Asigna el nombre de la delegación.
        this.direccion = direccion; // Asigna la dirección.
        this.telefono = telefono; // Asigna el teléfono.
        this.email = email; // Asigna el email.
        this.latitud = latitud; // Asigna la latitud.
        this.longitud = longitud; // Asigna la longitud.
        this.logoUrl = logoUrl; // Asigna la URL o ruta del logo.
    } // Fin del constructor.

    public long getIdDelegacion() { // Devuelve el id de la delegación.
        return idDelegacion; // Retorna idDelegacion.
    } // Fin de getIdDelegacion.

    public void setIdDelegacion(long idDelegacion) { // Establece el id de la delegación.
        this.idDelegacion = idDelegacion; // Asigna idDelegacion.
    } // Fin de setIdDelegacion.

    public String getNombre() { // Devuelve el nombre.
        return nombre; // Retorna nombre.
    } // Fin de getNombre.

    public void setNombre(String nombre) { // Establece el nombre.
        this.nombre = nombre; // Asigna nombre.
    } // Fin de setNombre.

    public String getDireccion() { // Devuelve la dirección.
        return direccion; // Retorna direccion.
    } // Fin de getDireccion.

    public void setDireccion(String direccion) { // Establece la dirección.
        this.direccion = direccion; // Asigna direccion.
    } // Fin de setDireccion.

    public String getTelefono() { // Devuelve el teléfono.
        return telefono; // Retorna telefono.
    } // Fin de getTelefono.

    public void setTelefono(String telefono) { // Establece el teléfono.
        this.telefono = telefono; // Asigna telefono.
    } // Fin de setTelefono.

    public String getEmail() { // Devuelve el email.
        return email; // Retorna email.
    } // Fin de getEmail.

    public void setEmail(String email) { // Establece el email.
        this.email = email; // Asigna email.
    } // Fin de setEmail.

    public Double getLatitud() { // Devuelve la latitud.
        return latitud; // Retorna latitud.
    } // Fin de getLatitud.

    public void setLatitud(Double latitud) { // Establece la latitud.
        this.latitud = latitud; // Asigna latitud.
    } // Fin de setLatitud.

    public Double getLongitud() { // Devuelve la longitud.
        return longitud; // Retorna longitud.
    } // Fin de getLongitud.

    public void setLongitud(Double longitud) { // Establece la longitud.
        this.longitud = longitud; // Asigna longitud.
    } // Fin de setLongitud.

    public String getLogoUrl() { // Devuelve logoUrl.
        return logoUrl; // Retorna logoUrl.
    } // Fin de getLogoUrl.

    public void setLogoUrl(String logoUrl) { // Establece logoUrl.
        this.logoUrl = logoUrl; // Asigna logoUrl.
    } // Fin de setLogoUrl.
} // Fin de la clase Delegacion.