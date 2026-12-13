package com.dm3.decasportapp; // Paquete principal de la app

import android.content.Intent; // Intent para leer los extras que manda el menú
import android.os.Bundle;      // Datos de estado de la Activity
import android.view.View;      // Clase base de las vistas
import android.widget.Button;  // Botón
import android.widget.TextView; // Etiqueta de texto

import androidx.appcompat.app.AppCompatActivity;         // Clase base de las pantallas
import androidx.recyclerview.widget.LinearLayoutManager; // Coloca las filas una debajo de otra
import androidx.recyclerview.widget.RecyclerView;        // Lista desplazable

import com.dm3.decasportapp.db.AppDatabase; // Base de datos Room
import com.dm3.decasportapp.db.Producto;    // Artículo del catálogo
import com.google.android.material.appbar.MaterialToolbar; // Barra superior con el botón atrás

import java.util.List; // Listas

import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import com.dm3.decasportapp.db.Cliente;
import java.util.ArrayList;

import android.widget.Toast;

/**
 * Realizar pedidos - PASO "Selección de artículos y cálculo del pedido".
 *
 * Qué hace:
 *  1. Lee el catálogo de la delegación desde SQLite (en un Thread, nunca en el hilo principal).
 *  2. Lo muestra con botones - y + para elegir las unidades de cada artículo (máximo = existencias).
 *  3. Cada vez que cambia una cantidad recalcula y muestra: nº de artículos, unidades y TOTAL en euros.
 *  4. Las cantidades se guardan en PedidoEnCurso, así se conservan al salir y volver a la pantalla.
 *
 * Pendiente para los siguientes puntos: elegir partner, pantalla de resumen y confirmar el pedido.
 */
public class PedidosActivity extends AppCompatActivity implements PedidoProductoAdapter.CambioListener {

    private int idUsuarioSesion = -1;    // Id del comercial conectado (llega desde MainActivity)
    private int idDelegacionSesion = -1; // Id de su delegación (llega desde MainActivity)

    private PedidoProductoAdapter adapter; // Adaptador de la lista de artículos
    private TextView tvVacio;              // Mensaje "no hay artículos" cuando el catálogo está vacío
    private TextView tvLineas;             // Texto "N artículos · M unidades"
    private TextView tvTotal;              // Importe total del pedido
    private Button btnVaciar;              // Botón para quitar todas las cantidades

    private Spinner spPartner;                                // Desplegable de partners del comercial
    private final List<Cliente> partners = new ArrayList<>(); // Partners cargados

    @Override
    protected void onCreate(Bundle savedInstanceState) { // Se ejecuta al crearse la pantalla
        super.onCreate(savedInstanceState);               // Obligatorio: llama al onCreate de la clase padre
        setContentView(R.layout.activity_pedidos);        // Carga res/layout/activity_pedidos.xml

        PedidoEnCurso.get().restaurarSiVacio(this); // Si Android mató la app, recupera el borrador guardado

        Intent intent = getIntent();                                       // Intent con el que se abrió esta pantalla
        if (intent != null) {                                              // Comprueba que exista
            idUsuarioSesion = intent.getIntExtra("USUARIO_ID", -1);         // Lee USUARIO_ID (-1 si no llegó)
            idDelegacionSesion = intent.getIntExtra("DELEGACION_ID", -1);   // Lee DELEGACION_ID (-1 si no llegó)
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbarPedidos); // Barra superior del layout
        toolbar.setNavigationOnClickListener(v -> finish()); // La flecha atrás cierra esta pantalla y vuelve al menú

        tvVacio = findViewById(R.id.tvVacioPedido);     // Enlaza el texto de lista vacía
        tvLineas = findViewById(R.id.tvResumenLineas);  // Enlaza el texto de artículos y unidades
        tvTotal = findViewById(R.id.tvTotalPedido);     // Enlaza el importe total
        btnVaciar = findViewById(R.id.btnVaciarPedido); // Enlaza el botón vaciar

        spPartner = findViewById(R.id.spPartner); // Enlaza el desplegable de partners

        adapter = new PedidoProductoAdapter(this);                         // Adaptador; "this" recibirá los avisos de cambio
        RecyclerView lista = findViewById(R.id.rvPedidoProductos);         // Lista desplazable del layout
        lista.setLayoutManager(new LinearLayoutManager(this));             // Filas una debajo de otra
        lista.setAdapter(adapter);                                         // Conecta la lista con el adaptador

        // Botón para ver el resumen o detalle del pedido

        Button btnVerResumen = findViewById(R.id.btnVerResumen);
        if (btnVerResumen != null) {
            btnVerResumen.setOnClickListener(v -> {

                PedidoEnCurso pedido = PedidoEnCurso.get(); // Obtiene los datos actuales del pedido que se está preparando
                if (pedido.getIdPartner() == -1) {
                    // Muestra un mensaje flotante avisando de que hay que elegir un partner
                    Toast.makeText(this, R.string.pedido_aviso_partner, Toast.LENGTH_SHORT).show();
                    return;
                }
                if (pedido.numLineas() == 0) {
                    // Muestra un mensaje flotante avisando de que el pedido está vacío
                    Toast.makeText(this, R.string.pedido_aviso_vacio, Toast.LENGTH_SHORT).show();
                    return;
                }
                // Prepara el salto desde la pantalla actual (PedidosActivity) a la de resumen (ResumenPedidoActivity)
                Intent intentResumen = new Intent(PedidosActivity.this, ResumenPedidoActivity.class);
                intentResumen.putExtra("USUARIO_ID", idUsuarioSesion);
                intentResumen.putExtra("DELEGACION_ID", idDelegacionSesion);
                // Ejecuta el salto y abre la pantalla de resumen del pedido
                startActivity(intentResumen);
            });
        }

        // Botón "Vaciar pedido": pone todas las cantidades a 0 y redibuja
        btnVaciar.setOnClickListener(v -> {
            PedidoEnCurso.get().vaciarLineas();   // Borra las líneas (el partner elegido se conserva)
            adapter.notifyDataSetChanged();       // Redibuja las filas con cantidad 0
            actualizarTotales();                  // Recalcula el total (será 0,00 €)
        });

        cargarPartners(); // Rellena el desplegable de partners
        cargarCatalogo(); // Lee los artículos de SQLite y los muestra
    }

    /** Al volver a la pantalla: si el pedido anterior ya se confirmó, empezamos uno nuevo limpio. */
    @Override
    protected void onStart() {
        super.onStart();
        PedidoEnCurso pedido = PedidoEnCurso.get();
        if (pedido.isConfirmado()) {          // Venimos de confirmar un pedido: toca uno nuevo
            pedido.vaciar();                  // Líneas, partner, fecha y estado a cero
            adapter.notifyDataSetChanged();   // Redibuja las filas con cantidad 0
            actualizarTotales();
            if (spPartner.getAdapter() != null) spPartner.setSelection(0, false); // Vuelve a "Selecciona un partner"
        }
    }

    /** Al salir de la pantalla (girar, segundo plano...) guarda el borrador en disco. */
    @Override
    protected void onStop() {
        // Ejecuta el comportamiento estándar de Android al detener la pantalla
        super.onStop();
        // Guarda el estado actual del pedido en el disco del móvil para que no se pierda si el sistema cierra la app
        PedidoEnCurso.get().guardar(this);
    }

    /** Carga la lista de partners del comercial y los muestra en el menú desplegable de la pantalla */
    private void cargarPartners() {
        // Abre la conexión con la base de datos de la aplicación
        final AppDatabase db = AppDatabase.getInstance(this);

        // Inicia un proceso en segundo plano para consultar los datos sin que la pantalla se quede congelada
        new Thread(() -> {
            // Busca en la base de datos todos los clientes/partners asignados al comercial actual
            final List<Cliente> lista = db.clienteDao().obtenerPorUsuario(idUsuarioSesion);

            // Vuelve al hilo principal para poder actualizar los elementos visuales de la pantalla
            runOnUiThread(() -> {
                // Limpia la lista antigua de partners para no repetir datos
                partners.clear();
                // Guarda los nuevos partners obtenidos de la base de datos
                partners.addAll(lista);

                // Crea una lista de textos para guardar solo los nombres que verá el comercial en el desplegable
                List<String> nombres = new ArrayList<>();
                // Añade en la primera posición (0) el texto por defecto (ej: "Selecciona un partner")
                nombres.add(getString(R.string.pedido_sin_partner));

                // Guarda la posición del partner que ya estuviera elegido en el pedido (empieza en 0 por defecto)
                int posicionGuardada = 0;

                // Recorre uno a uno todos los partners de la lista
                for (int i = 0; i < partners.size(); i++) {
                    // Añade el nombre de este partner a la lista del desplegable
                    nombres.add(partners.get(i).getNombre());

                    // Comprueba si este partner es el mismo que ya estaba guardado en el pedido actual
                    if (partners.get(i).getIdCliente() == PedidoEnCurso.get().getIdPartner()) {
                        // Guarda su posición sumando 1 (porque el puesto 0 lo ocupa el texto por defecto)
                        posicionGuardada = i + 1;
                    }
                }

                // Prepara el diseño visual del desplegable con la lista de nombres
                ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, nombres);
                // Carga los nombres dentro del menú desplegable de la pantalla
                spPartner.setAdapter(ad);
                // Deja marcado automáticamente el partner que ya estaba seleccionado antes
                spPartner.setSelection(posicionGuardada, false);

                // Detecta cuando el comercial toca el desplegable y elige una opción
                spPartner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    // Se ejecuta cada vez que el comercial selecciona un elemento de la lista
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                        // Si elige la primera opción (0 = "Selecciona un partner")...
                        if (pos == 0) {
                            // ...quita cualquier partner asignado al pedido actual
                            PedidoEnCurso.get().setPartner(-1, "");
                        } else {
                            // Si elige un partner, lo busca en la lista (restando 1 por la opción por defecto)
                            Cliente c = partners.get(pos - 1);
                            // Guarda el ID y el nombre de ese partner en el pedido actual
                            PedidoEnCurso.get().setPartner(c.getIdCliente(), c.getNombre());
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) { }
                });
            });
        // Pone en marcha el proceso en segundo plano
        }).start();
    }


    /** Lee el catálogo de la delegación en un Thread y lo muestra en la lista. */
    private void cargarCatalogo() {
        final AppDatabase db = AppDatabase.getInstance(this); // Base de datos (Singleton)
        new Thread(() -> { // Hilo de fondo: Room no permite consultar en el hilo principal
            final List<Producto> lista = db.productoDao().obtenerPorDelegacion(idDelegacionSesion); // Consulta SQLite
            runOnUiThread(() -> { // Volvemos al hilo principal para tocar la interfaz
                adapter.setProductos(lista);                                   // Rellena la lista
                tvVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE); // Aviso si no hay artículos
                actualizarTotales();                                           // Muestra el total de lo que ya hubiera elegido
            });
        }).start(); // Arranca el hilo
    }

    /** Se llama desde el adaptador cada vez que el comercial pulsa - o +. */
    @Override
    public void alCambiarCantidad() {
        actualizarTotales(); // Recalcula el total
    }

    /** Recalcula y escribe: nº de artículos, unidades y total en euros. */
    private void actualizarTotales() {
        PedidoEnCurso pedido = PedidoEnCurso.get(); // Pedido en curso (cantidades elegidas)
        tvLineas.setText(getString(R.string.pedido_lineas, pedido.numLineas(), pedido.totalUnidades())); // "N artículos · M unidades"
        tvTotal.setText(CalculoPedido.formatear(pedido.totalCentimos(adapter.getProductos()))); // Total en euros
        btnVaciar.setEnabled(pedido.numLineas() > 0); // Solo se puede vaciar si hay algo elegido
    }
}
