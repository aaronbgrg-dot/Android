package com.dm3.decasportapp; // Paquete principal de la app

import android.content.Intent; // Intent para abrir pantallas y leer extras
import android.os.Bundle;      // Datos de estado de la Activity
import android.view.View;      // Clase base de las vistas
import android.widget.Button;  // Botón
import android.widget.TextView;// Etiqueta de texto

import androidx.activity.EdgeToEdge;             // Modo pantalla completa
import androidx.appcompat.app.AppCompatActivity; // Clase base de pantallas
import androidx.core.graphics.Insets;            // Márgenes de las barras del sistema
import androidx.core.view.ViewCompat;            // Compatibilidad de vistas
import androidx.core.view.WindowInsetsCompat;    // Información de las barras del sistema

public class MainActivity extends AppCompatActivity { // Pantalla principal, a la que se llega tras el login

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
        Intent intent = getIntent();                            // Recupera el Intent que abrió esta pantalla
        String nombre = intent.getStringExtra("NOMBRE");        // Lee el extra de texto NOMBRE
        int idUsuario = intent.getIntExtra("USUARIO_ID", -1);   // Lee el id del usuario (-1 si no llega)
        int idDelegacion = intent.getIntExtra("DELEGACION_ID", -1); // Lee la delegación (-1 si no llega). Aún no se usa; servirá más adelante

        TextView tvBienvenida = findViewById(R.id.tvBienvenida);        // Enlaza con el TextView del saludo
        tvBienvenida.setText(getString(R.string.bienvenida, nombre));   // Escribe "Bienvenido, <nombre>" (el %1$s del string se sustituye por nombre)

        // Busca en activity_main.xml el botón con id btnClientesPartners y lo guarda en una variable
        Button btnClientesPartners = findViewById(R.id.btnClientesPartners);

        // Configura qué ocurre cuando el usuario pulsa el botón btnClientesPartners (v es la vista pulsada)
        btnClientesPartners.setOnClickListener(v -> {

            // Crea un Intent llamado clientesIntent para abrir ClientesPartnersActivity desde MainActivity (sin chocar con el Intent anterior)
            Intent clientesIntent = new Intent(MainActivity.this, ClientesPartnersActivity.class);

            // Adjunta al Intent el ID del usuario conectado bajo la clave "USUARIO_ID"
            clientesIntent.putExtra("USUARIO_ID", idUsuario);

            // Adjunta al Intent el ID de delegación bajo la clave "DELEGACION_ID"
            clientesIntent.putExtra("DELEGACION_ID", idDelegacion);

            // Lanza ClientesPartnersActivity y abre la pantalla de clientes/partners
            startActivity(clientesIntent);

        // Cierra el listener del clic y termina la sentencia
        });

        Button btnCerrarSesion = findViewById(R.id.btnCerrarSesion);    // Enlaza con el botón de cerrar sesión
        btnCerrarSesion.setOnClickListener(new View.OnClickListener() { // Qué hacer al pulsarlo
            @Override
            public void onClick(View v) {
                Intent volver = new Intent(MainActivity.this, LoginActivity.class); // Intent explícito de vuelta al login
                startActivity(volver); // Abre el login
                finish();              // Cierra MainActivity para no poder volver con "atrás" sin iniciar sesión
            }
        });
    }
}
