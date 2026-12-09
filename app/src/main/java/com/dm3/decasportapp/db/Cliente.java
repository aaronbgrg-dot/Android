package com.dm3.decasportapp.db; // Paquete donde se ubican las clases de base de datos de la app.

import androidx.room.ColumnInfo; // Permite asignar el nombre exacto de cada columna en SQLite.
import androidx.room.Entity; // Marca la clase como entidad/tabla de Room.
import androidx.room.ForeignKey; // Permite declarar relaciones con otras tablas.
import androidx.room.Index; // Permite crear índices para optimizar consultas.
import androidx.room.PrimaryKey; // Marca la clave primaria de la tabla.

@Entity( // Define la tabla "clientes" en Room.
        tableName = "clientes", // Nombre físico de la tabla en SQLite.
        foreignKeys = { // Lista de claves foráneas de la tabla clientes.
                @ForeignKey( // Relación con el usuario/comercial asignado.
                        entity = Usuario.class, // Entidad padre usuarios.
                        parentColumns = "id_usuario", // Columna clave en usuarios.
                        childColumns = "id_usuario", // Columna foránea en clientes.
                        onDelete = ForeignKey.RESTRICT // Impide borrar un usuario si tiene clientes asignados.
                ), // Cierra la clave foránea de id_usuario.
                @ForeignKey( // Relación con la delegación provincial.
                        entity = Delegacion.class, // Entidad padre delegaciones.
                        parentColumns = "id_delegacion", // Columna clave en delegaciones.
                        childColumns = "id_delegacion", // Columna foránea en clientes.
                        onDelete = ForeignKey.RESTRICT // Impide borrar una delegación si tiene clientes asociados.
                ) // Cierra la clave foránea de id_delegacion.
        }, // Cierra foreignKeys.
        indices = { // Lista de índices de la tabla clientes.
                @Index("id_usuario"), // Índice para búsquedas por comercial.
                @Index("id_delegacion"), // Índice para búsquedas por delegación.
                @Index("enviado_delegacion") // Índice para localizar clientes pendientes de envío diario.
        } // Cierra indices.
) // Cierra @Entity.
public class Cliente { // Declara la clase pública Cliente.

    @PrimaryKey(autoGenerate = true) // Clave primaria autoincremental.
    @ColumnInfo(name = "id_cliente") // Nombre de columna en SQLite.
    private int idCliente; // Identificador único del cliente/partner.

    @ColumnInfo(name = "id_usuario") // Nombre de columna en SQLite.
    private int idUsuario; // Comercial asignado o que dio de alta al cliente.

    @ColumnInfo(name = "id_delegacion") // Nombre de columna en SQLite.
    private int idDelegacion; // Delegación a la que pertenece el cliente.

    @ColumnInfo(name = "nombre") // Nombre de columna en SQLite.
    private String nombre; // Nombre comercial o razón social del partner.

    @ColumnInfo(name = "direccion") // Nombre de columna en SQLite.
    private String direccion; // Dirección física del cliente.

    @ColumnInfo(name = "localidad") // Nombre de columna en SQLite para la localidad.
    private String localidad; // Localidad o ciudad del cliente/partner.

    @ColumnInfo(name = "telefono") // Nombre de columna en SQLite.
    private int telefono; // Teléfono de contacto.

    @ColumnInfo(name = "email") // Nombre de columna en SQLite.
    private String email; // Correo electrónico de contacto.

    @ColumnInfo(name = "tipo_cliente") // Nombre de columna en SQLite.
    private String tipoCliente; // Tipo de cliente: 'POTENCIAL' o 'FIDELIZADO'.

    @ColumnInfo(name = "email_confirmacion_enviado") // Nombre de columna en SQLite.
    private int emailConfirmacionEnviado; // Indica si se envió correo de confirmación (0 no, 1 sí).

    @ColumnInfo(name = "enviado_delegacion") // Nombre de columna en SQLite.
    private int enviadoDelegacion; // Estado de envío a delegación (0 pendiente, 1 enviado).

    @ColumnInfo(name = "fecha_alta") // Nombre de columna en SQLite.
    private String fechaAlta; // Fecha de alta del cliente en formato texto.

    public Cliente() { // Constructor vacío necesario cuando se instancia con new Cliente() y setters.
    } // Fin del constructor vacío.

    public Cliente(int idUsuario, int idDelegacion, String nombre, String direccion, // Inicia el constructor completo con localidad.
                   String localidad, int telefono, String email, String tipoCliente, // Continúa los parámetros del constructor completo.
                   int emailConfirmacionEnviado, int enviadoDelegacion, String fechaAlta) { // Cierra los parámetros sin idCliente (autoincremental).
        this.idUsuario = idUsuario; // Asigna el id del comercial.
        this.idDelegacion = idDelegacion; // Asigna el id de delegación.
        this.nombre = nombre; // Asigna el nombre del partner.
        this.direccion = direccion; // Asigna la dirección.
        this.localidad = localidad; // Asigna la localidad.
        this.telefono = telefono; // Asigna el teléfono.
        this.email = email; // Asigna el email.
        this.tipoCliente = tipoCliente; // Asigna el tipo de cliente.
        this.emailConfirmacionEnviado = emailConfirmacionEnviado; // Asigna si se envió el email.
        this.enviadoDelegacion = enviadoDelegacion; // Asigna si se envió a delegación.
        this.fechaAlta = fechaAlta; // Asigna la fecha de alta.
    } // Fin del constructor completo.

    public int getIdCliente() { // Obtiene idCliente.
        return idCliente; // Devuelve idCliente.
    } // Fin de getIdCliente.

    public void setIdCliente(int idCliente) { // Establece idCliente.
        this.idCliente = idCliente; // Asigna idCliente.
    } // Fin de setIdCliente.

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

    public String getNombre() { // Obtiene nombre.
        return nombre; // Devuelve nombre.
    } // Fin de getNombre.

    public void setNombre(String nombre) { // Establece nombre.
        this.nombre = nombre; // Asigna nombre.
    } // Fin de setNombre.

    public String getDireccion() { // Obtiene direccion.
        return direccion; // Devuelve direccion.
    } // Fin de getDireccion.

    public void setDireccion(String direccion) { // Establece direccion.
        this.direccion = direccion; // Asigna direccion.
    } // Fin de setDireccion.

    public String getLocalidad() { // Obtiene localidad.
        return localidad; // Devuelve localidad.
    } // Fin de getLocalidad.

    public void setLocalidad(String localidad) { // Establece localidad.
        this.localidad = localidad; // Asigna localidad.
    } // Fin de setLocalidad.

    public int getTelefono() { // Obtiene telefono.
        return telefono; // Devuelve telefono.
    } // Fin de getTelefono.

    public void setTelefono(int telefono) { // Establece telefono.
        this.telefono = telefono; // Asigna telefono.
    } // Fin de setTelefono.

    public String getEmail() { // Obtiene email.
        return email; // Devuelve email.
    } // Fin de getEmail.

    public void setEmail(String email) { // Establece email.
        this.email = email; // Asigna email.
    } // Fin de setEmail.

    public String getTipoCliente() { // Obtiene tipoCliente.
        return tipoCliente; // Devuelve tipoCliente.
    } // Fin de getTipoCliente.

    public void setTipoCliente(String tipoCliente) { // Establece tipoCliente.
        this.tipoCliente = tipoCliente; // Asigna tipoCliente.
    } // Fin de setTipoCliente.

    public int getEmailConfirmacionEnviado() { // Obtiene emailConfirmacionEnviado.
        return emailConfirmacionEnviado; // Devuelve emailConfirmacionEnviado.
    } // Fin de getEmailConfirmacionEnviado.

    public void setEmailConfirmacionEnviado(int emailConfirmacionEnviado) { // Establece emailConfirmacionEnviado.
        this.emailConfirmacionEnviado = emailConfirmacionEnviado; // Asigna emailConfirmacionEnviado.
    } // Fin de setEmailConfirmacionEnviado.

    public int getEnviadoDelegacion() { // Obtiene enviadoDelegacion.
        return enviadoDelegacion; // Devuelve enviadoDelegacion.
    } // Fin de getEnviadoDelegacion.

    public void setEnviadoDelegacion(int enviadoDelegacion) { // Establece enviadoDelegacion.
        this.enviadoDelegacion = enviadoDelegacion; // Asigna enviadoDelegacion.
    } // Fin de setEnviadoDelegacion.

    public String getFechaAlta() { // Obtiene fechaAlta.
        return fechaAlta; // Devuelve fechaAlta.
    } // Fin de getFechaAlta.

    public void setFechaAlta(String fechaAlta) { // Establece fechaAlta.
        this.fechaAlta = fechaAlta; // Asigna fechaAlta.
    } // Fin de setFechaAlta.
} // Fin de la clase Cliente.