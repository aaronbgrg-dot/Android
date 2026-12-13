package com.dm3.decasportapp; // Paquete principal de la app

import com.dm3.decasportapp.db.Producto; // Artículo del catálogo

import java.util.LinkedHashMap; // Mapa que conserva el orden en que se añadieron los datos
import java.util.List;          // Listas
import java.util.Map;           // Mapas clave -> valor

import java.text.SimpleDateFormat; // Formatea fechas a texto (ej: "dd/MM/yyyy")
import java.util.Date;             // Representa una fecha y hora
import java.util.Locale;           // Define el idioma y región para el formato

import android.content.Context; // Da acceso a recursos y funciones del sistema en la aplicación.
import android.content.SharedPreferences; // Permite guardar y leer datos sencillos de forma persistente (como la sesión).


/**
 * Pedido que el comercial está preparando ahora mismo.
 *
 * Es un SINGLETON (una única instancia para toda la app), igual que AppDatabase:
 * así las cantidades elegidas NO se pierden al salir de la pantalla y volver a entrar,
 * ni al girar el móvil. Solo guarda en memoria: si Android cierra la app, se vacía
 * (guardarlo en SQLite como borrador se hará en la parte de "flujo del pedido").
 *
 * Guarda solo pares "id del artículo -> unidades". Los precios se leen siempre del catálogo.
 */
public final class PedidoEnCurso {

    private static PedidoEnCurso instancia; // La única instancia que existirá

    // Cantidad elegida de cada artículo. Solo se guardan los que tienen al menos 1 unidad.
    private final Map<Integer, Integer> cantidades = new LinkedHashMap<>();

    // ----- Partner elegido para el pedido -----
    private int idPartner = -1;          // -1 = ningún partner elegido todavía
    private String nombrePartner = "";   // Nombre del partner elegido

    private String fecha = "";           // Fecha del pedido: se fija UNA vez, al empezar

    private boolean confirmado = false;  // true cuando se pulsa "Confirmar pedido"
    private String numeroPedido = "";    // Se asigna al confirmar

    private static final String PREFS = "pedido_en_curso"; // Nombre del fichero de SharedPreferences

    private PedidoEnCurso() { // Constructor privado: nadie fuera puede hacer "new PedidoEnCurso()"
    }

    /** Devuelve la instancia única (la crea la primera vez). synchronized: seguro si dos hilos la piden a la vez. */
    public static synchronized PedidoEnCurso get() {
        if (instancia == null) {              // Primera vez: todavía no existe
            instancia = new PedidoEnCurso();  // La creamos
        }
        return instancia;                     // Siempre devolvemos la misma
    }

    /** Unidades elegidas de un artículo (0 si no se ha elegido). */
    public int getCantidad(int idProducto) {
        Integer c = cantidades.get(idProducto); // Busca el artículo en el mapa
        return c == null ? 0 : c;               // Si no está, son 0 unidades
    }

    /** Fija las unidades de un artículo. Si son 0 (o menos) el artículo se quita del pedido. */
    public void setCantidad(int idProducto, int cantidad) {
        if (cantidad <= 0) {                        // 0 unidades = no está en el pedido
            cantidades.remove(idProducto);          // Lo quitamos del mapa
        } else {
            cantidades.put(idProducto, cantidad);   // Lo añadimos o actualizamos
        }
    }

    /** Número de artículos distintos en el pedido (las "líneas"). */
    public int numLineas() {
        return cantidades.size(); // Un elemento del mapa = una línea
    }

    /** Total de unidades de todos los artículos juntos. */
    public int totalUnidades() {
        int suma = 0;                                  // Acumulador
        for (int c : cantidades.values()) suma += c;   // Suma las unidades de cada línea
        return suma;
    }

    /**
     * Importe total del pedido, en céntimos.
     * Recorre el catálogo y, por cada artículo elegido, suma precio x cantidad.
     */
    public long totalCentimos(List<Producto> catalogo) {
        long total = 0;                                      // Acumulador en céntimos
        for (Producto p : catalogo) {                        // Mira cada artículo del catálogo
            int cant = getCantidad(p.getIdProducto());       // ¿Cuántas unidades se han elegido?
            if (cant > 0) {                                  // Solo cuentan los elegidos
                total += CalculoPedido.subtotalCentimos(p.getPrecioVenta(), cant); // Suma su subtotal
            }
        }
        return total;
    }

    /** Vacía el pedido entero (líneas, partner y fecha). */
    public void vaciar() {
        cantidades.clear();
        idPartner = -1;
        nombrePartner = "";
        fecha = ""; // La próxima vez se fijará la fecha del nuevo pedido
        confirmado = false; // Vuelve a estado borrador
        numeroPedido = "";
    }

    /** Fecha del sistema al empezar el pedido. No cambia al girar la pantalla. */
    public String getFecha() {
        if (fecha.isEmpty()) { // Primera vez: fijamos la fecha de hoy
            fecha = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        }
        return fecha;
    }

    /** true si el comercial ya ha confirmado el pedido. */
    public boolean isConfirmado() {
        return confirmado;
    }

    /** Número del pedido (vacío hasta que se confirma). */
    public String getNumeroPedido() {
        return numeroPedido;
    }

    /** Marca el pedido como confirmado y le asigna número. Si ya estaba confirmado no hace nada. */
    public void confirmar() {
        if (confirmado) return;
        numeroPedido = "PED-" + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
        confirmado = true;
    }

    /** Solo borra las líneas (botón "Vaciar pedido"): conserva el partner elegido. */
    public void vaciarLineas() {
        cantidades.clear();
    }

    /** Id del partner elegido (-1 si no hay ninguno). */
    public int getIdPartner() {
        return idPartner;
    }

    /** Nombre del partner elegido. */
    public String getNombrePartner() {
        return nombrePartner;
    }

    /** Guarda el partner elegido. */
    public void setPartner(int id, String nombre) {
        this.idPartner = id; // Asigna el ID recibido al partner del pedido actual

        this.nombrePartner = nombre == null ? "" : nombre; // Asigna el nombre recibido; si viene vacío o nulo, guarda un texto en blanco para evitar errores
    }

    /** Guarda el borrador en disco, por si Android mata la app en segundo plano. */
    public synchronized void guardar(Context ctx) {
        // Crea un constructor de texto eficiente para juntar todos los productos y cantidades en una sola cadena
        StringBuilder sb = new StringBuilder();
        // Recorre cada producto y su cantidad en el pedido para convertirlos al formato "id:cantidad;"
        for (Map.Entry<Integer, Integer> e : cantidades.entrySet()) {
            // Añade el ID del producto, dos puntos, la cantidad y un punto y coma al texto
            sb.append(e.getKey()).append(':').append(e.getValue()).append(';');
        }
        // Abre el archivo de preferencias privadas de la app y empieza a editarlo
        ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                // Guarda el texto con todos los productos y cantidades
                .putString("lineas", sb.toString())
                // Guarda el ID del partner elegido
                .putInt("idPartner", idPartner)
                // Guarda el nombre del partner elegido
                .putString("nombrePartner", nombrePartner)
                // Guarda la fecha del pedido
                .putString("fecha", fecha)
                // Guarda si el pedido ya está confirmado o no
                .putBoolean("confirmado", confirmado)
                // Guarda el número de pedido generado
                .putString("numeroPedido", numeroPedido)
                // Aplica y guarda todos los cambios en disco en segundo plano
                .apply();
    }

    /** Recupera el borrador del disco SOLO si en memoria no hay nada. */
    public synchronized void restaurarSiVacio(Context ctx) {
        // Si ya hay productos, un partner o el pedido está confirmado en memoria, no hace nada y sale
        if (!cantidades.isEmpty() || idPartner != -1 || confirmado) return;
        // Abre el archivo de preferencias donde se guardó el borrador del pedido
        SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        // Lee el texto de las líneas y lo trocea por cada punto y coma (;) para sacar cada producto
        for (String par : sp.getString("lineas", "").split(";")) {
            // Separa cada trozo por los dos puntos (:) para obtener por un lado el ID y por otro la cantidad
            String[] x = par.split(":");
            // Comprueba que se hayan obtenido exactamente 2 datos (ID y cantidad)
            if (x.length == 2) {
                // Intenta convertir ambos textos a números enteros de forma segura
                try {
                    // Añade el producto (ID) y sus unidades (cantidad) de vuelta al pedido en memoria
                    cantidades.put(Integer.parseInt(x[0]), Integer.parseInt(x[1]));
                } catch (NumberFormatException ignorada) {
                    // Si algún dato estaba corrupto y no es un número válido, lo ignora y sigue con el siguiente
                }
            }
        }
        // Recupera el ID del partner guardado (o -1 si no había ninguno)
        idPartner = sp.getInt("idPartner", -1);
        // Recupera el nombre del partner guardado (o texto vacío si no había)
        nombrePartner = sp.getString("nombrePartner", "");
        // Recupera la fecha guardada del pedido
        fecha = sp.getString("fecha", "");
        // Recupera el estado de confirmación del pedido
        confirmado = sp.getBoolean("confirmado", false);
        // Recupera el número de pedido guardado
        numeroPedido = sp.getString("numeroPedido", "");
    }

    /** Borra el borrador guardado en disco (al terminar el pedido). */
    public void borrarGuardado(Context ctx) {
        // Abre el archivo de preferencias, borra todo su contenido y aplica el cambio
        ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply();
    }
}
