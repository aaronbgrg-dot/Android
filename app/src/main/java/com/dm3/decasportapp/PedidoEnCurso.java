package com.dm3.decasportapp; // Paquete principal de la app

import com.dm3.decasportapp.db.Producto; // Artículo del catálogo

import java.util.LinkedHashMap; // Mapa que conserva el orden en que se añadieron los datos
import java.util.List;          // Listas
import java.util.Map;           // Mapas clave -> valor

import java.text.SimpleDateFormat; // Formatea fechas a texto (ej: "dd/MM/yyyy")
import java.util.Date;             // Representa una fecha y hora
import java.util.Locale;           // Define el idioma y región para el formato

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
}
