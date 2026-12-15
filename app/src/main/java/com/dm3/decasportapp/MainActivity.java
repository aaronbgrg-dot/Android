package com.dm3.decasportapp; // Paquete principal de la app

import android.annotation.SuppressLint; // Permite desactivar un aviso concreto del análisis de código
import android.content.ActivityNotFoundException; // Error que salta si no hay ninguna app para abrir un Intent
import android.content.Intent; // Intent para abrir pantallas y leer extras
import android.net.Uri;        // Direcciones tipo tel:, mailto: o https:
import android.os.Bundle;      // Datos de estado de la Activity
import android.webkit.WebView; // Vista que muestra una página web (la usamos para el mapa)
import android.webkit.WebViewClient; // Hace que los enlaces del mapa se abran dentro del WebView
import android.widget.TextView;// Etiqueta de texto
import android.widget.Toast;   // Mensaje corto en pantalla

import androidx.activity.EdgeToEdge;             // Modo pantalla completa
import androidx.appcompat.app.AppCompatActivity; // Clase base de pantallas
import androidx.core.graphics.Insets;            // Márgenes de las barras del sistema
import androidx.core.view.ViewCompat;            // Compatibilidad de vistas
import androidx.core.view.WindowInsetsCompat;    // Información de las barras del sistema

import com.dm3.decasportapp.db.AppDatabase;      // Base de datos Room de la app
import com.dm3.decasportapp.db.Delegacion;       // Fila de la tabla delegaciones

/**
 * MENÚ PRINCIPAL / PANTALLA DE BIENVENIDA: pantalla a la que se llega tras el login.
 * Arriba muestra los datos corporativos (logo, empresa, delegación, dirección, teléfono, email y mapa),
 * leídos de la tabla "delegaciones" de Room. Al pulsar el teléfono se abre el marcador y al pulsar
 * el email se abre la app de correo.
 * Debajo muestra un botón por cada opción de la app y abre la pantalla correspondiente
 * pasándole los datos de la sesión (USUARIO_ID y DELEGACION_ID).
 *
 * Para añadir una opción nueva: 1) botón en activity_main.xml, 2) texto en strings_menu.xml (es/en/eu),
 * 3) declarar la Activity en el AndroidManifest y 4) una línea con abrirSeccion(...) aquí.
 */
public class MainActivity extends AppCompatActivity { // Pantalla principal (menú)

    private int idUsuario = -1;    // Id del comercial conectado (se recibe de LoginActivity)
    private int idDelegacion = -1; // Id de su delegación (se recibe de LoginActivity)

    // Coordenadas que se usan en el mapa si la delegación aún no tiene latitud/longitud en la base de datos
    // (de momento: Donostia-San Sebastián). Cuando la tabla tenga las coordenadas reales, se usan esas.
    private static final double LATITUD_POR_DEFECTO = 43.3183;
    private static final double LONGITUD_POR_DEFECTO = -1.9812;

    @Override
    protected void onCreate(Bundle savedInstanceState) { // Se ejecuta al crearse la pantalla
        super.onCreate(savedInstanceState);               // Llama al onCreate de la clase padre (obligatorio)
        EdgeToEdge.enable(this);                          // Activa pantalla completa bajo las barras del sistema
        setContentView(R.layout.activity_main);           // Carga res/layout/activity_main.xml
        final int pad = (int) (32 * getResources().getDisplayMetrics().density); // 32dp convertidos a píxeles
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> { // Cuando se conozcan las barras...
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());      // ...obtiene su tamaño
            v.setPadding(systemBars.left + pad, systemBars.top + pad, systemBars.right + pad, systemBars.bottom + pad); // Padding = barras + 32dp
            return insets; // Devuelve los insets al sistema
        });

        // Datos recibidos desde LoginActivity
        Intent intent = getIntent();                                  // Recupera el Intent que abrió esta pantalla
        String nombre = intent.getStringExtra("NOMBRE");              // Lee el extra de texto NOMBRE
        idUsuario = intent.getIntExtra("USUARIO_ID", -1);             // Lee el id del usuario (-1 si no llega)
        idDelegacion = intent.getIntExtra("DELEGACION_ID", -1);       // Lee la delegación (-1 si no llega)

        TextView tvBienvenida = findViewById(R.id.tvBienvenida);      // Enlaza con el TextView del saludo
        tvBienvenida.setText(getString(R.string.bienvenida, nombre)); // Escribe "Bienvenido, <nombre>"

        cargarDatosCorporativos(); // Rellena la tarjeta con los datos de la delegación del comercial

        // Cada botón del menú abre su pantalla. Si alguien aún no ha hecho la suya, abre la pantalla "en construcción".
        findViewById(R.id.btnAgenda).setOnClickListener(v -> abrirSeccion(AgendaActivity.class));                       // Agenda de visitas
        findViewById(R.id.btnClientesPartners).setOnClickListener(v -> abrirSeccion(ClientesPartnersActivity.class));   // Clientes / Partners
        findViewById(R.id.btnCatalogo).setOnClickListener(v -> abrirSeccion(CatalogoActivity.class));                   // Catálogo de productos
        findViewById(R.id.btnPedidos).setOnClickListener(v -> abrirSeccion(PedidosActivity.class));                     // Realizar pedidos
        findViewById(R.id.btnEnviarDelegacion).setOnClickListener(v -> abrirSeccion(EnviarDelegacionActivity.class));   // Enviar a delegación
        findViewById(R.id.btnGestion).setOnClickListener(v -> abrirSeccion(GestionActivity.class));                     // Consultas, altas, bajas y modificaciones

        findViewById(R.id.btnCerrarSesion).setOnClickListener(v -> { // Qué hacer al pulsar "Cerrar sesión"
            Intent volver = new Intent(MainActivity.this, LoginActivity.class); // Intent explícito de vuelta al login
            startActivity(volver); // Abre el login
            finish();              // Cierra el menú para no poder volver con "atrás" sin iniciar sesión
        });
    }

    /**
     * Abre una pantalla del menú pasándole los datos de la sesión.
     * @param destino clase de la Activity que se quiere abrir (por ejemplo CatalogoActivity.class)
     */
    private void abrirSeccion(Class<?> destino) {
        Intent i = new Intent(MainActivity.this, destino); // Intent explícito hacia la pantalla elegida
        i.putExtra("USUARIO_ID", idUsuario);               // Pasa el id del comercial conectado
        i.putExtra("DELEGACION_ID", idDelegacion);         // Pasa el id de su delegación
        startActivity(i);                                  // Abre la pantalla
    }

    /**
     * Lee la delegación del comercial en la base de datos y rellena la tarjeta de datos corporativos.
     * Room no permite consultar en el hilo principal, así que la consulta va en un hilo secundario
     * y después se vuelve al hilo principal (runOnUiThread) para tocar la pantalla.
     */
    private void cargarDatosCorporativos() {
        new Thread(() -> { // Hilo de fondo para la consulta
            Delegacion delegacion = AppDatabase.getInstance(getApplicationContext()) // Base de datos
                    .delegacionDao()                                                 // DAO de delegaciones
                    .obtenerPorId(idDelegacion);                                     // Delegación del comercial (null si no existe)
            runOnUiThread(() -> mostrarDatosCorporativos(delegacion)); // Vuelve al hilo principal para pintar
        }).start(); // Arranca el hilo
    }

    /**
     * Pinta los datos de la delegación en la tarjeta y prepara el teléfono, el email y el mapa.
     * @param delegacion delegación leída de la base de datos (puede ser null si no se encuentra)
     */
    private void mostrarDatosCorporativos(Delegacion delegacion) {
        if (delegacion == null) { // No hay datos de la delegación
            Toast.makeText(this, R.string.delegacion_no_encontrada, Toast.LENGTH_SHORT).show(); // Avisa al usuario
            mostrarMapa(LATITUD_POR_DEFECTO, LONGITUD_POR_DEFECTO); // Muestra el mapa con la ubicación por defecto
            return; // No sigue: no hay textos que poner
        }

        ((TextView) findViewById(R.id.tvDelegacion)).setText(delegacion.nombre);    // Nombre de la delegación
        ((TextView) findViewById(R.id.tvDireccion)).setText(delegacion.direccion);  // Dirección

        TextView tvTelefono = findViewById(R.id.tvTelefono); // Enlaza con el teléfono
        tvTelefono.setText(delegacion.telefono);             // Escribe el número
        tvTelefono.setOnClickListener(v -> {                 // Al pulsar el teléfono...
            Intent llamar = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + delegacion.telefono)); // ...Intent que abre el marcador con el número
            startActivity(llamar); // ACTION_DIAL solo marca: el usuario decide si llama (no necesita permiso)
        });

        TextView tvEmail = findViewById(R.id.tvEmail); // Enlaza con el email
        tvEmail.setText(delegacion.email);             // Escribe el correo
        tvEmail.setOnClickListener(v -> {              // Al pulsar el email...
            Intent correo = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + delegacion.email)); // ...Intent que abre el correo con el destinatario puesto
            try {
                startActivity(correo); // Abre la app de correo
            } catch (ActivityNotFoundException e) { // Si el móvil no tiene ninguna app de correo
                Toast.makeText(this, R.string.sin_app_correo, Toast.LENGTH_SHORT).show(); // Avisa en vez de cerrarse
            }
        });

        // Coordenadas del mapa: las de la base de datos si existen; si no, las de por defecto
        double latitud = delegacion.latitud != null ? delegacion.latitud : LATITUD_POR_DEFECTO;
        double longitud = delegacion.longitud != null ? delegacion.longitud : LONGITUD_POR_DEFECTO;
        mostrarMapa(latitud, longitud); // Carga el mapa
    }

    /**
     * Carga en el WebView un mapa de OpenStreetMap centrado en las coordenadas, con un marcador.
     * Usa la librería Leaflet (se descarga de internet), que dibuja el mapa con imágenes normales:
     * así funciona también en emuladores y móviles sin WebGL.
     * Usa el permiso INTERNET que ya está declarado en el AndroidManifest.
     * SuppressLint("SetJavaScriptEnabled"): Android avisa de que activar JavaScript puede ser peligroso
     * si se cargan páginas de terceros; aquí solo cargamos nuestro propio HTML con el mapa, así que es seguro.
     */
    @SuppressLint("SetJavaScriptEnabled")
    private void mostrarMapa(double latitud, double longitud) {
        WebView webMapa = findViewById(R.id.webMapa);        // Enlaza con el WebView del layout
        webMapa.getSettings().setJavaScriptEnabled(true);    // Leaflet necesita JavaScript
        webMapa.setWebViewClient(new WebViewClient());       // Los enlaces se abren dentro del WebView, no en el navegador
        String coordenadas = latitud + "," + longitud;       // Por ejemplo "43.3183,-1.9812"
        String html = "<!DOCTYPE html><html><head>"
                + "<meta name='viewport' content='width=device-width, initial-scale=1'>"
                + "<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'>" // Estilos de Leaflet
                + "<script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script>"        // Librería Leaflet
                + "<style>html,body,#mapa{margin:0;height:100%;}</style>"                           // El mapa ocupa todo el WebView
                + "</head><body><div id='mapa'></div><script>"
                + "var mapa = L.map('mapa').setView([" + coordenadas + "], 16);"                    // Centra el mapa con zoom 16
                + "L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',"                   // Imágenes del mapa de OpenStreetMap
                + "{maxZoom: 19, attribution: '&copy; OpenStreetMap'}).addTo(mapa);"                // Crédito obligatorio de OpenStreetMap
                + "L.marker([" + coordenadas + "]).addTo(mapa);"                                    // Marcador en la delegación
                + "</script></body></html>";
        // loadDataWithBaseURL en vez de loadUrl: carga el HTML que hemos escrito aquí mismo.
        // La dirección base hace que OpenStreetMap reciba un origen válido al pedir las imágenes.
        webMapa.loadDataWithBaseURL("https://www.openstreetmap.org/", html, "text/html", "UTF-8", null);
    }
}
