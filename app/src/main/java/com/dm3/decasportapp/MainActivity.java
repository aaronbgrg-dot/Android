package com.dm3.decasportapp; // Paquete principal de la app

import android.content.Intent; // Intent para abrir pantallas y leer extras
import android.os.Bundle;      // Datos de estado de la Activity
import android.widget.TextView;// Etiqueta de texto

import androidx.activity.EdgeToEdge;             // Modo pantalla completa
import androidx.appcompat.app.AppCompatActivity; // Clase base de pantallas
import androidx.core.graphics.Insets;            // Márgenes de las barras del sistema
import androidx.core.view.ViewCompat;            // Compatibilidad de vistas
import androidx.core.view.WindowInsetsCompat;    // Información de las barras del sistema

/**
 * MENÚ PRINCIPAL: pantalla a la que se llega tras el login.
 * Muestra un botón por cada opción de la app y abre la pantalla correspondiente
 * pasándole los datos de la sesión (USUARIO_ID y DELEGACION_ID).
 *
 * Para añadir una opción nueva: 1) botón en activity_main.xml, 2) texto en strings_menu.xml (es/en/eu),
 * 3) declarar la Activity en el AndroidManifest y 4) una línea con abrirSeccion(...) aquí.
 */
public class MainActivity extends AppCompatActivity { // Pantalla principal (menú)

    private int idUsuario = -1;    // Id del comercial conectado (se recibe de LoginActivity)
    private int idDelegacion = -1; // Id de su delegación (se recibe de LoginActivity)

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
}
