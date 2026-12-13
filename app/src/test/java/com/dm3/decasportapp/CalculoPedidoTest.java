package com.dm3.decasportapp; // Mismo paquete que la clase que se prueba

import static org.junit.Assert.assertEquals; // Compara el resultado esperado con el real

import org.junit.Test; // Marca cada método como una prueba

/** Pruebas de los cálculos del pedido. Se ejecutan sin móvil: clic derecho > Run 'CalculoPedidoTest'. */
public class CalculoPedidoTest {

    @Test
    public void centimos_redondeaBien() {
        assertEquals(1995, CalculoPedido.centimos(19.95)); // 19,95 € son 1995 céntimos
        assertEquals(10, CalculoPedido.centimos(0.1));     // 0,10 € son 10 céntimos
    }

    @Test
    public void subtotal_esPrecioPorCantidad() {
        assertEquals(3990, CalculoPedido.subtotalCentimos(19.95, 2)); // 2 x 19,95 = 39,90
        assertEquals(0, CalculoPedido.subtotalCentimos(19.95, 0));    // 0 unidades = 0 €
    }

    @Test
    public void sumaDeDecimales_noTieneErrores() {
        // Con double, 0.1 + 0.2 daría 0.30000000000000004; en céntimos da exactamente 30
        long total = CalculoPedido.subtotalCentimos(0.1, 1) + CalculoPedido.subtotalCentimos(0.2, 1);
        assertEquals(30, total);
    }

    @Test
    public void limitar_respetaMinimoYStock() {
        assertEquals(0, CalculoPedido.limitar(-3, 10));  // Negativo -> 0
        assertEquals(10, CalculoPedido.limitar(15, 10)); // Más que el stock -> el stock
        assertEquals(4, CalculoPedido.limitar(4, 10));   // Correcta -> igual
        assertEquals(0, CalculoPedido.limitar(1, 0));    // Agotado -> no se puede pedir
    }
}
