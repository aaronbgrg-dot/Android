package com.dm3.decasportapp.api; // Paquete de las clases de acceso a la API REST

import com.dm3.decasportapp.db.Producto; // Artículo del catálogo

import org.json.JSONArray;  // Lista JSON  [ {...}, {...} ]  (viene incluida en Android, no hace falta ninguna librería)
import org.json.JSONObject; // Objeto JSON  { "clave": valor }

import java.io.BufferedReader;      // Lee texto línea a línea
import java.io.IOException;         // Error de entrada/salida (red)
import java.io.InputStreamReader;   // Convierte los bytes recibidos en texto
import java.net.HttpURLConnection;  // Conexión HTTP (incluida en Java/Android)
import java.net.URL;                // Dirección web
import java.nio.charset.StandardCharsets; // Codificación UTF-8
import java.util.ArrayList;         // Listas
import java.util.List;              // Listas

/**
 * Llamada a la API REST del catálogo SIN librerías externas: HttpURLConnection + JSON de Android.
 * IMPORTANTE: este método hace una petición de red, así que NUNCA se puede llamar desde el hilo principal.
 * CatalogoActivity lo llama dentro de un Thread (igual que el login con Room).
 */
public class CatalogoApi {

    // >>> URL DEL SERVIDOR<<<
    public static final String URL_CATALOGO = "http://192.168.97.64:3267/decasport/productos";

    private CatalogoApi() { // Constructor privado: solo se usa el método estático
    }

    /** Descarga los artículos de la delegación. Lanza una excepción si no hay red o el servidor responde con error. */
    public static List<Producto> descargarProductos(int idDelegacion) throws Exception {
        URL url = new URL(URL_CATALOGO + "?id_delegacion=" + idDelegacion); // GET productos?id_delegacion=N
        HttpURLConnection con = (HttpURLConnection) url.openConnection();     // Abre la conexión
        try {
            con.setRequestMethod("GET");   // Petición GET (leer)
            con.setConnectTimeout(8000);   // Máximo 8 s para conectar (así la app no se queda esperando para siempre)
            con.setReadTimeout(8000);      // Máximo 8 s para recibir los datos

            int codigo = con.getResponseCode();               // Código HTTP de la respuesta (200 = OK, 404, 500...)
            if (codigo != HttpURLConnection.HTTP_OK) {        // Si no es 200...
                throw new IOException("El servidor respondió con el código " + codigo); // ...se considera un error
            }

            BufferedReader lector = new BufferedReader(       // Lee la respuesta como texto
                    new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder json = new StringBuilder();         // Aquí se junta todo el texto recibido
            String linea;                                     // Línea actual
            while ((linea = lector.readLine()) != null) {     // Lee hasta que no queden líneas
                json.append(linea);                           // Añade la línea al texto completo
            }
            lector.close();                                   // Cierra el lector

            JSONArray array = new JSONArray(json.toString()); // Convierte el texto en una lista JSON
            List<Producto> lista = new ArrayList<>();         // Lista de artículos resultante
            for (int i = 0; i < array.length(); i++) {        // Recorre cada elemento del JSON
                JSONObject o = array.getJSONObject(i);        // Elemento i (un artículo)

                // Si el JSON trae id_delegacion y es de otra delegación, se ignora (por si el servidor no filtra)
                if (o.has("id_delegacion") && !o.isNull("id_delegacion")
                        && o.getInt("id_delegacion") != idDelegacion) {
                    continue; // Pasa al siguiente artículo
                }

                Producto p = new Producto();                          // Nuevo artículo
                p.setIdProducto(o.getInt("id_producto"));             // Lee cada clave del JSON y la guarda en el objeto
                p.setIdCategoria(o.optInt("id_categoria", 0));        // optInt: si no existe la clave, usa 0
                p.setCodigo(o.optString("codigo", ""));               // optString: si no existe, usa ""
                p.setNombre(o.optString("nombre", ""));               // Nombre
                p.setImagenUrl(o.isNull("imagen_url") ? null : o.optString("imagen_url", null)); // Imagen (puede ser null)
                p.setPrecioVenta(o.optDouble("precio_venta", 0));     // Precio
                p.setStockInicioSemana(o.optInt("stock_inicio_semana", 0)); // Existencias
                p.setFechaActualizacionSemana(o.isNull("fecha_actualizacion_semana") ? null
                        : o.optString("fecha_actualizacion_semana", null)); // Fecha (puede ser null)
                lista.add(p);                                         // Añade el artículo a la lista
            }
            return lista; // Devuelve los artículos descargados
        } finally {
            con.disconnect(); // Cierra siempre la conexión, haya ido bien o mal
        }
    }
}
