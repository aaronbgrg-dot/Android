package com.dm3.decasportapp; // Paquete principal de la app

import java.util.Locale; // Para escribir los importes según el idioma del móvil

/**
 * Operaciones de cálculo del pedido. Es una clase "pura": no usa nada de Android,
 * así se puede probar con un test normal (ver CalculoPedidoTest).
 *
 * TRUCO IMPORTANTE: el dinero se calcula en CÉNTIMOS (números enteros, tipo long).
 * Los números decimales (double) dan errores de redondeo (0.1 + 0.2 = 0.30000000000000004),
 * y en un pedido no podemos permitirlos. Solo al mostrar el importe se vuelve a euros.
 */
public final class CalculoPedido {

    private CalculoPedido() { // Constructor privado: esta clase solo tiene métodos estáticos, no se crea con "new"
    }

    /** Convierte euros a céntimos redondeando: 19.95 € -> 1995. */
    public static long centimos(double euros) {
        return Math.round(euros * 100); // Multiplica por 100 y redondea al entero más cercano
    }

    /** Subtotal de una línea del pedido = precio x cantidad (en céntimos). */
    public static long subtotalCentimos(double precioEuros, int cantidad) {
        return centimos(precioEuros) * cantidad; // Precio unitario en céntimos por las unidades pedidas
    }

    /**
     * Ajusta una cantidad a lo permitido: nunca negativa y nunca mayor que las existencias.
     * Ejemplos: limitar(-2, 10) = 0 ; limitar(15, 10) = 10 ; limitar(4, 10) = 4.
     */
    public static int limitar(int cantidad, int existencias) {
        if (cantidad < 0) return 0;                          // No se pueden pedir unidades negativas
        if (cantidad > existencias) return Math.max(existencias, 0); // No se puede pedir más de lo que hay (ni con stock negativo)
        return cantidad;                                     // Cantidad correcta: se deja igual
    }

    /** Escribe céntimos como texto con 2 decimales y el símbolo del euro: 1995 -> "19,95 €". */
    public static String formatear(long centimos) {
        return String.format(Locale.getDefault(), "%.2f €", centimos / 100.0); // Pasa a euros solo para mostrar
    }
}
