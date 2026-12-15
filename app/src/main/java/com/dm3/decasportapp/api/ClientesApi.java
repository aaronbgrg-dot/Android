package com.dm3.decasportapp.api; // Paquete donde se agrupan las clases de acceso a la API REST.

import com.dm3.decasportapp.db.Cliente; // Importa el modelo Cliente de la base de datos.

import org.json.JSONArray; // Clase de Android para manejar listas JSON [ {...}, {...} ].
import org.json.JSONObject; // Clase de Android para manejar objetos JSON { "clave": valor }.

import java.io.BufferedReader; // Lector para leer la respuesta del servidor línea a línea.
import java.io.IOException; // Excepción para errores de entrada/salida o de red.
import java.io.InputStreamReader; // Convierte el flujo de bytes de red en caracteres legibles.
import java.io.OutputStream; // Flujo de salida para enviar datos (JSON) al servidor en peticiones POST/PUT.
import java.net.HttpURLConnection; // Clase estándar de Java/Android para realizar peticiones HTTP.
import java.net.URL; // Clase que representa la dirección web del endpoint.
import java.nio.charset.StandardCharsets; // Define la codificación UTF-8 para evitar problemas con tildes y eñes.
import java.util.ArrayList; // Implementación de lista dinámica en memoria.
import java.util.List; // Interfaz genérica de listas.

/**
 * Clase encargada de conectar con la API REST de clientes (/decasport/clientesApp)
 * usando HttpURLConnection y JSON nativo de Android (sin librerías externas).
 * IMPORTANTE: Todas las llamadas deben hacerse desde un hilo secundario (nunca en el hilo principal).
 */
public class ClientesApi { // Declara la clase pública ClientesApi.

    // URL base del endpoint de clientes en el servidor Express.
    public static final String URL_CLIENTES = "http://192.168.97.64/decasport/clientesApp"; // Dirección del endpoint.

    private ClientesApi() { // Constructor privado para evitar que se instancie la clase (solo métodos estáticos).
    } // Fin del constructor privado.

    /**
     * Descarga todos los clientes desde la API mediante una petición GET.
     * Lanza una excepción si falla la red o el servidor devuelve un error HTTP.
     */
    public static List<Cliente> descargarClientes() throws Exception { // Método estático que devuelve la lista de clientes.
        URL url = new URL(URL_CLIENTES); // Crea el objeto URL con la dirección del endpoint.
        HttpURLConnection con = (HttpURLConnection) url.openConnection(); // Abre la conexión HTTP con el servidor.
        try { // Bloque try para asegurar que la conexión se cierre al terminar en el finally.
            con.setRequestMethod("GET"); // Indica que la petición HTTP es de tipo GET (lectura).
            con.setConnectTimeout(8000); // Tiempo máximo de espera (8 segundos) para establecer conexión.
            con.setReadTimeout(8000); // Tiempo máximo de espera (8 segundos) para recibir los datos.

            int codigo = con.getResponseCode(); // Obtiene el código de respuesta HTTP del servidor (200, 404, 500...).
            if (codigo != HttpURLConnection.HTTP_OK) { // Comprueba si el código recibido es distinto de 200 OK.
                throw new IOException("El servidor respondió con el código " + codigo); // Lanza error si no fue 200.
            } // Fin de la comprobación del código HTTP.

            BufferedReader lector = new BufferedReader( // Prepara el lector de texto sobre la respuesta del servidor.
                    new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8)); // Lee los bytes como UTF-8.
            StringBuilder json = new StringBuilder(); // Acumulador donde se irá construyendo el texto JSON completo.
            String linea; // Variable temporal para guardar cada línea leída.
            while ((linea = lector.readLine()) != null) { // Lee línea por línea hasta que no queden más datos.
                json.append(linea); // Añade la línea leída al StringBuilder.
            } // Fin del bucle de lectura.
            lector.close(); // Cierra el flujo de lectura para liberar recursos.

            JSONArray array = new JSONArray(json.toString()); // Convierte el texto JSON recibido en un array JSON.
            List<Cliente> lista = new ArrayList<>(); // Crea la lista vacía donde se guardarán los objetos Cliente.
            for (int i = 0; i < array.length(); i++) { // Recorre cada posición del array JSON.
                JSONObject o = array.getJSONObject(i); // Extrae el objeto JSON correspondiente a un cliente.

                Cliente c = new Cliente(); // Crea una nueva instancia vacía de Cliente.
                c.setIdCliente(o.optInt("id_cliente", o.optInt("id", 0))); // Lee id_cliente (o id como alternativa).
                c.setIdUsuario(o.optInt("id_usuario", 1)); // Lee el ID del comercial asignado (1 por defecto).
                c.setIdDelegacion(o.optInt("id_delegacion", 1)); // Lee el ID de la delegación (1 por defecto).
                c.setNombre(o.optString("nombre", "")); // Lee el nombre del cliente/partner.
                c.setDireccion(o.optString("direccion", "")); // Lee la dirección física.
                c.setLocalidad(o.optString("localidad", "")); // Lee la localidad o ciudad.
                c.setTelefono(o.optInt("telefono", 0)); // Lee el teléfono como número entero.
                c.setEmail(o.optString("email", "")); // Lee el correo electrónico.
                c.setTipoCliente(o.optString("tipo_cliente", "POTENCIAL")); // Lee el tipo de cliente (POTENCIAL/FIDELIZADO).
                c.setEmailConfirmacionEnviado(o.optInt("email_confirmacion_enviado", 0)); // Lee si se envió email (0 o 1).
                c.setEnviadoDelegacion(o.optInt("enviado_delegacion", 0)); // Lee si se envió a delegación (0 o 1).
                c.setFechaAlta(o.isNull("fecha_alta") ? "" : o.optString("fecha_alta", "")); // Lee fecha_alta si no es null.
                lista.add(c); // Añade el cliente ya rellenado a la lista resultante.
            } // Fin del bucle for que recorre el JSONArray.
            return lista; // Devuelve la lista completa de clientes descargados.
        } finally { // Se ejecuta siempre, tanto si la petición tuvo éxito como si lanzó una excepción.
            con.disconnect(); // Cierra la conexión HTTP para no dejar sockets abiertos.
        } // Fin del bloque finally.
    } // Fin del método descargarClientes.

    /**
     * Envía un nuevo cliente a la API mediante una petición POST con cuerpo JSON
     * y devuelve el objeto Cliente creado con el ID asignado por el servidor.
     */
    public static Cliente crearCliente(Cliente cliente) throws Exception { // Método estático para dar de alta un cliente.
        URL url = new URL(URL_CLIENTES); // Crea el objeto URL con la dirección del endpoint.
        HttpURLConnection con = (HttpURLConnection) url.openConnection(); // Abre la conexión HTTP con el servidor.
        try { // Bloque try para garantizar el cierre de la conexión en el finally.
            con.setRequestMethod("POST"); // Indica que la petición HTTP es de tipo POST (creación).
            con.setRequestProperty("Content-Type", "application/json; charset=UTF-8"); // Avisa que enviamos JSON en UTF-8.
            con.setDoOutput(true); // Habilita el envío de datos en el cuerpo (body) de la petición.
            con.setConnectTimeout(8000); // Tiempo máximo de espera (8 segundos) para conectar.
            con.setReadTimeout(8000); // Tiempo máximo de espera (8 segundos) para recibir la respuesta.

            JSONObject body = new JSONObject(); // Crea el objeto JSON que se enviará al servidor.
            body.put("id_usuario", cliente.getIdUsuario()); // Añade el ID del comercial al JSON.
            body.put("id_delegacion", cliente.getIdDelegacion()); // Añade el ID de la delegación al JSON.
            body.put("nombre", cliente.getNombre()); // Añade el nombre del cliente al JSON.
            body.put("direccion", cliente.getDireccion()); // Añade la dirección al JSON.
            body.put("localidad", cliente.getLocalidad()); // Añade la localidad al JSON.
            body.put("telefono", cliente.getTelefono()); // Añade el teléfono al JSON.
            body.put("email", cliente.getEmail()); // Añade el email al JSON.
            body.put("tipo_cliente", cliente.getTipoCliente() != null ? cliente.getTipoCliente() : "POTENCIAL"); // Añade tipo.

            try (OutputStream os = con.getOutputStream()) { // Abre el flujo de salida para escribir el JSON.
                os.write(body.toString().getBytes(StandardCharsets.UTF_8)); // Convierte el JSON a bytes UTF-8 y lo envía.
            } // Cierra automáticamente el OutputStream al salir del try-with-resources.

            int codigo = con.getResponseCode(); // Obtiene el código de respuesta HTTP (201 Created o 200 OK).
            if (codigo != HttpURLConnection.HTTP_CREATED && codigo != HttpURLConnection.HTTP_OK) { // Si no es 201 ni 200...
                throw new IOException("El servidor respondió con el código " + codigo); // ...lanza excepción de error.
            } // Fin de la comprobación del código HTTP.

            BufferedReader lector = new BufferedReader( // Prepara el lector para leer el cliente devuelto por la API.
                    new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8)); // Lee la respuesta en UTF-8.
            StringBuilder resp = new StringBuilder(); // Acumulador para el JSON de respuesta.
            String linea; // Variable temporal para cada línea leída.
            while ((linea = lector.readLine()) != null) { // Lee línea por línea la respuesta del servidor.
                resp.append(linea); // Añade cada línea al StringBuilder.
            } // Fin del bucle de lectura.
            lector.close(); // Cierra el lector.

            JSONObject o = new JSONObject(resp.toString()); // Convierte la respuesta JSON en un JSONObject.
            Cliente creado = new Cliente(); // Crea el objeto Cliente que devolverá el método.
            creado.setIdCliente(o.optInt("id_cliente", o.optInt("id", 0))); // Guarda el ID asignado por el servidor.
            creado.setIdUsuario(o.optInt("id_usuario", cliente.getIdUsuario())); // Guarda el ID del comercial.
            creado.setIdDelegacion(o.optInt("id_delegacion", cliente.getIdDelegacion())); // Guarda el ID de delegación.
            creado.setNombre(o.optString("nombre", cliente.getNombre())); // Guarda el nombre confirmado.
            creado.setDireccion(o.optString("direccion", cliente.getDireccion())); // Guarda la dirección confirmada.
            creado.setLocalidad(o.optString("localidad", cliente.getLocalidad())); // Guarda la localidad confirmada.
            creado.setTelefono(o.optInt("telefono", cliente.getTelefono())); // Guarda el teléfono confirmado.
            creado.setEmail(o.optString("email", cliente.getEmail())); // Guarda el email confirmado.
            creado.setTipoCliente(o.optString("tipo_cliente", "POTENCIAL")); // Guarda el tipo de cliente.
            creado.setEmailConfirmacionEnviado(o.optInt("email_confirmacion_enviado", 0)); // Guarda estado de email.
            creado.setEnviadoDelegacion(o.optInt("enviado_delegacion", 0)); // Guarda estado de envío a delegación.
            creado.setFechaAlta(o.isNull("fecha_alta") ? "" : o.optString("fecha_alta", "")); // Guarda fecha de alta.
            return creado; // Devuelve el objeto Cliente ya creado en el servidor.
        } finally { // Se ejecuta siempre al finalizar la petición.
            con.disconnect(); // Cierra la conexión HTTP.
        } // Fin del bloque finally.
    } // Fin del método crearCliente.

    /**
     * Actualiza un cliente existente en la API mediante una petición PUT
     * hacia /decasport/clientesApp/{id_cliente}.
     */
    public static Cliente actualizarCliente(Cliente cliente) throws Exception { // Método estático para modificar un cliente.
        URL url = new URL(URL_CLIENTES + "/" + cliente.getIdCliente()); // Construye la URL con el ID del cliente a editar.
        HttpURLConnection con = (HttpURLConnection) url.openConnection(); // Abre la conexión HTTP con el servidor.
        try { // Bloque try para cerrar siempre la conexión en el finally.
            con.setRequestMethod("PUT"); // Indica que la petición HTTP es de tipo PUT (actualización).
            con.setRequestProperty("Content-Type", "application/json; charset=UTF-8"); // Avisa que enviamos JSON en UTF-8.
            con.setDoOutput(true); // Habilita el envío de datos JSON en el cuerpo de la petición.
            con.setConnectTimeout(8000); // Tiempo máximo de espera (8 segundos) para conectar.
            con.setReadTimeout(8000); // Tiempo máximo de espera (8 segundos) para recibir respuesta.

            JSONObject body = new JSONObject(); // Crea el objeto JSON con los datos modificados.
            body.put("id_cliente", cliente.getIdCliente()); // Incluye el ID del cliente.
            body.put("id_usuario", cliente.getIdUsuario()); // Incluye el ID del comercial.
            body.put("id_delegacion", cliente.getIdDelegacion()); // Incluye el ID de la delegación.
            body.put("nombre", cliente.getNombre()); // Incluye el nombre actualizado.
            body.put("direccion", cliente.getDireccion()); // Incluye la dirección actualizada.
            body.put("localidad", cliente.getLocalidad()); // Incluye la localidad actualizada.
            body.put("telefono", cliente.getTelefono()); // Incluye el teléfono actualizado.
            body.put("email", cliente.getEmail()); // Incluye el correo electrónico actualizado.
            body.put("tipo_cliente", cliente.getTipoCliente() != null ? cliente.getTipoCliente() : "POTENCIAL"); // Incluye tipo.

            try (OutputStream os = con.getOutputStream()) { // Abre el flujo de salida para escribir el JSON.
                os.write(body.toString().getBytes(StandardCharsets.UTF_8)); // Envía los bytes del JSON en UTF-8.
            } // Cierra automáticamente el OutputStream.

            int codigo = con.getResponseCode(); // Obtiene el código HTTP de respuesta (200 OK o 204 No Content).
            if (codigo != HttpURLConnection.HTTP_OK && codigo != HttpURLConnection.HTTP_NO_CONTENT) { // Si hubo error...
                throw new IOException("El servidor respondió con el código " + codigo); // ...lanza excepción.
            } // Fin de la comprobación del código HTTP.

            return cliente; // Devuelve el objeto cliente ya actualizado.
        } finally { // Se ejecuta siempre al terminar la petición.
            con.disconnect(); // Cierra la conexión HTTP.
        } // Fin del bloque finally.
    } // Fin del método actualizarCliente.
} // Fin de la clase ClientesApi.