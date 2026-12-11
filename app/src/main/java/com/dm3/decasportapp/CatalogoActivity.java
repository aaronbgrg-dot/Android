package com.dm3.decasportapp; // Paquete principal de la app

import android.content.Intent;             // Intent para leer los extras que manda el menú
import android.content.SharedPreferences;  // Almacén clave-valor para recordar cuándo se sincronizó por última vez
import android.os.Bundle;                  // Datos de estado de la Activity
import android.util.Log;                   // Escribe mensajes en el Logcat (para ver errores)
import android.view.View;                  // Clase base de las vistas
import android.widget.Button;              // Botón
import android.widget.ProgressBar;         // Barra de progreso
import android.widget.TextView;            // Etiqueta de texto
import android.widget.Toast;               // Mensaje emergente corto

import androidx.appcompat.app.AppCompatActivity;         // Clase base de las pantallas
import androidx.recyclerview.widget.LinearLayoutManager; // Coloca las filas una debajo de otra
import androidx.recyclerview.widget.RecyclerView;        // Lista desplazable

import com.dm3.decasportapp.api.CatalogoApi;
import com.dm3.decasportapp.db.AppDatabase;      // Base de datos Room
import com.dm3.decasportapp.db.Producto;         // Artículo del catálogo
import com.dm3.decasportapp.db.ProductoDao;      // Consultas de artículos en SQLite
import com.google.android.material.appbar.MaterialToolbar; // Barra superior con el botón atrás

import java.text.SimpleDateFormat; // Formato de fechas
import java.util.ArrayList;        // Listas
import java.util.Date;             // Fecha actual
import java.util.List;             // Listas
import java.util.Locale;           // Idioma/región para formatear fechas

/**
 * Catálogo de productos (código, nombre, imagen, precio y existencias).
 *
 * CÓMO FUNCIONA (la red y la base de datos van SIEMPRE en un Thread, nunca en el hilo principal, así la pantalla no se bloquea):
 *  1. Al abrir, lee el catálogo guardado en SQLite (Room) y lo muestra al instante.
 *  2. Si no hay datos o la copia tiene más de 7 días, lo descarga de la API REST (CatalogoApi).
 *  3. Lo descargado se guarda en SQLite (borrando antes el catálogo antiguo de esa delegación) y se vuelve a mostrar.
 *  4. Si la API falla (sin red, servidor apagado...), la app NO se cae: sigue mostrando lo guardado en SQLite y avisa en rojo.
 *  5. El botón "Actualizar catálogo" fuerza una sincronización cuando se quiera.
 */
public class CatalogoActivity extends AppCompatActivity { // Pantalla de esta opción del menú

    private static final String TAG = "Catalogo";                    // Etiqueta para filtrar los mensajes en el Logcat
    private static final long SEMANA_MS = 7L * 24 * 60 * 60 * 1000;  // 7 días en milisegundos: antigüedad máxima de la copia local
    private static final String PREFS = "catalogo_prefs";            // Nombre del archivo de preferencias
    private static final String CLAVE_SYNC = "ultima_sync_delegacion_"; // Prefijo de la clave: se le añade el id de delegación

    private int idUsuarioSesion = -1;    // Id del comercial conectado (llega desde MainActivity)
    private int idDelegacionSesion = -1; // Id de su delegación (llega desde MainActivity)

    private AppDatabase db;            // Base de datos (para las transacciones)
    private ProductoDao productoDao;   // Acceso a la tabla productos
    private ProductoAdapter adapter;   // Adaptador de la lista
    private SharedPreferences prefs;   // Preferencias donde se guarda la fecha de la última sincronización

    private ProgressBar progressCatalogo; // Barra de progreso mientras se descarga
    private TextView tvEstado;            // Mensajes de estado / error
    private TextView tvUltimaSync;        // "Última actualización: ..."
    private TextView tvVacio;             // "No hay artículos" cuando la lista está vacía
    private Button btnActualizar;         // Botón "Actualizar catálogo"

    private boolean sincronizando = false; // true mientras hay una descarga en curso (evita lanzar dos a la vez)

    @Override
    protected void onCreate(Bundle savedInstanceState) { // Se ejecuta al crearse la pantalla
        super.onCreate(savedInstanceState);               // Obligatorio: llama al onCreate de la clase padre
        setContentView(R.layout.activity_catalogo);       // Carga res/layout/activity_catalogo.xml

        Intent intent = getIntent();                                       // Intent con el que se abrió esta pantalla
        if (intent != null) {                                              // Comprueba que exista
            idUsuarioSesion = intent.getIntExtra("USUARIO_ID", -1);         // Lee USUARIO_ID (-1 si no llegó)
            idDelegacionSesion = intent.getIntExtra("DELEGACION_ID", -1);   // Lee DELEGACION_ID (-1 si no llegó)
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbarCatalogo); // Barra superior del layout
        toolbar.setNavigationOnClickListener(v -> finish()); // La flecha atrás cierra esta pantalla y vuelve al menú

        progressCatalogo = findViewById(R.id.progressCatalogo);   // Enlaza la barra de progreso
        tvEstado = findViewById(R.id.tvEstadoCatalogo);           // Enlaza el texto de estado
        tvUltimaSync = findViewById(R.id.tvUltimaSync);           // Enlaza el texto de última actualización
        tvVacio = findViewById(R.id.tvVacioCatalogo);             // Enlaza el texto de lista vacía
        btnActualizar = findViewById(R.id.btnActualizarCatalogo); // Enlaza el botón actualizar
        RecyclerView rv = findViewById(R.id.rvCatalogo);          // Enlaza la lista de artículos

        adapter = new ProductoAdapter();                          // Crea el adaptador
        rv.setLayoutManager(new LinearLayoutManager(this));       // Filas en vertical
        rv.setAdapter(adapter);                                   // Conecta la lista con el adaptador

        db = AppDatabase.getInstance(this);                       // Base de datos Room
        productoDao = db.productoDao();                           // DAO de productos
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);        // Preferencias privadas de la app

        btnActualizar.setOnClickListener(v -> sincronizar());     // "Actualizar catálogo" fuerza la descarga desde la API

        mostrarUltimaSync();   // Pinta la fecha de la última sincronización
        cargarDesdeLocal();    // Muestra lo guardado en SQLite y sincroniza si hace falta
    }

    /** Lee el catálogo de SQLite (en un Thread) y lo muestra. Después, si procede, sincroniza con la API. */
    private void cargarDesdeLocal() {
        new Thread(() -> { // Hilo de fondo: Room no permite consultar en el hilo principal
            final List<Producto> lista = productoDao.obtenerPorDelegacion(idDelegacionSesion); // Consulta SQLite
            runOnUiThread(() -> { // Volvemos al hilo principal para tocar la interfaz
                if (isFinishing() || isDestroyed()) return; // Si la pantalla ya se cerró, no hacer nada
                mostrarLista(lista); // Pinta los artículos locales
                if (lista.isEmpty() || copiaCaducada()) { // Sin datos o copia de más de 7 días
                    sincronizar(); // Descarga el catálogo de la API
                }
            });
        }).start(); // Arranca el hilo
    }

    /** Descarga el catálogo de la API REST (en un Thread), lo guarda en SQLite y refresca la lista. */
    private void sincronizar() {
        if (sincronizando) return;       // Ya hay una descarga en curso
        sincronizando = true;            // Marca que empieza
        mostrarCargando(true);           // Muestra la barra de progreso y desactiva el botón
        tvEstado.setVisibility(View.GONE); // Oculta mensajes de error anteriores

        new Thread(() -> { // Hilo de fondo: aquí van la red y la base de datos
            try {
                List<Producto> recibidos = CatalogoApi.descargarProductos(idDelegacionSesion); // Descarga de la API (puede lanzar excepción)

                String hoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()); // Fecha de hoy
                for (Producto p : recibidos) {                      // Recorre los artículos recibidos
                    p.setIdDelegacion(idDelegacionSesion);          // Los asocia a la delegación del comercial
                    if (p.getFechaActualizacionSemana() == null) {  // Si la API no manda fecha...
                        p.setFechaActualizacionSemana(hoy);         // ...se pone la de hoy
                    }
                }

                db.runInTransaction(() -> {                              // Transacción: o se guarda todo o nada
                    productoDao.borrarPorDelegacion(idDelegacionSesion); // Quita el catálogo antiguo de esta delegación
                    productoDao.insertarVarios(recibidos);               // Inserta el catálogo nuevo
                });
                prefs.edit().putLong(CLAVE_SYNC + idDelegacionSesion, System.currentTimeMillis()).apply(); // Recuerda cuándo se sincronizó

                final List<Producto> lista = productoDao.obtenerPorDelegacion(idDelegacionSesion); // Relee desde SQLite
                runOnUiThread(() -> { // Hilo principal
                    if (isFinishing() || isDestroyed()) return; // Pantalla cerrada: nada que hacer
                    sincronizando = false;                      // Termina la sincronización
                    mostrarCargando(false);                     // Oculta el progreso y reactiva el botón
                    mostrarLista(lista);                        // Pinta el catálogo actualizado
                    mostrarUltimaSync();                        // Actualiza el texto de última sincronización
                    Toast.makeText(this, getString(R.string.catalogo_actualizado, lista.size()), Toast.LENGTH_SHORT).show(); // "Catálogo actualizado (N artículos)"
                });
            } catch (Exception e) { // Sin red, servidor apagado, error HTTP, JSON mal formado...
                Log.e(TAG, "No se pudo sincronizar el catálogo", e); // Deja el motivo exacto en el Logcat
                runOnUiThread(this::finSincronizacionConError);       // Avisa en pantalla (los datos locales siguen visibles)
            }
        }).start(); // Arranca el hilo
    }

    /** Termina una sincronización fallida: quita el progreso y avisa, pero la lista local sigue visible. */
    private void finSincronizacionConError() {
        if (isFinishing() || isDestroyed()) return; // Pantalla cerrada
        sincronizando = false;                      // Termina la sincronización
        mostrarCargando(false);                     // Oculta el progreso y reactiva el botón
        tvEstado.setText(adapter.getItemCount() > 0
                ? R.string.catalogo_error_red          // "Sin conexión... mostrando los datos guardados en el móvil"
                : R.string.catalogo_error_red_vacio);  // "No se pudo cargar el catálogo..."
        tvEstado.setVisibility(View.VISIBLE);       // Lo hace visible
    }

    /** Pinta la lista y muestra el texto "No hay artículos" si está vacía. */
    private void mostrarLista(List<Producto> lista) {
        adapter.submitList(new ArrayList<>(lista));                        // Entrega una copia a la lista (DiffUtil calcula los cambios)
        tvVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE); // Aviso de lista vacía
    }

    /** Muestra u oculta la barra de progreso y bloquea el botón mientras se descarga. */
    private void mostrarCargando(boolean cargando) {
        progressCatalogo.setVisibility(cargando ? View.VISIBLE : View.GONE); // Barra visible solo al descargar
        btnActualizar.setEnabled(!cargando);                                  // Botón desactivado durante la descarga
    }

    /** true si nunca se sincronizó o la última sincronización fue hace más de 7 días. */
    private boolean copiaCaducada() {
        long ultima = prefs.getLong(CLAVE_SYNC + idDelegacionSesion, 0L);       // Momento de la última sincronización (0 = nunca)
        return ultima == 0L || System.currentTimeMillis() - ultima > SEMANA_MS; // ¿Hace más de una semana?
    }

    /** Escribe "Última actualización: dd/MM/yyyy HH:mm" o "Sin sincronizar todavía". */
    private void mostrarUltimaSync() {
        long ultima = prefs.getLong(CLAVE_SYNC + idDelegacionSesion, 0L); // Momento de la última sincronización
        if (ultima == 0L) {                                               // Nunca se ha sincronizado
            tvUltimaSync.setText(R.string.catalogo_sin_sync);             // "Sin sincronizar todavía"
        } else {
            String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date(ultima)); // Da formato a la fecha
            tvUltimaSync.setText(getString(R.string.catalogo_ultima_sync, fecha));                                 // "Última actualización: ..."
        }
    }
}
