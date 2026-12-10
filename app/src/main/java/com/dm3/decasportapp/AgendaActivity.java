package com.dm3.decasportapp; // Paquete principal de la app

import android.content.Intent; // Intent para leer los extras que manda el menú
import android.os.Bundle;      // Datos de estado de la Activity

import androidx.appcompat.app.AppCompatActivity; // Clase base de las pantallas

import com.google.android.material.appbar.MaterialToolbar; // Barra superior con el botón atrás

/**
 * Agenda de visitas del comercial: consultar visitas programadas y registrar nuevas.
 * PANTALLA PENDIENTE: la abre el menú (MainActivity) y ya recibe los datos de la sesión.
 * Quien la implemente solo tiene que añadir su lógica dentro de onCreate (o en nuevos métodos).
 */
public class AgendaActivity extends AppCompatActivity { // Pantalla de esta opción del menú

    private int idUsuarioSesion = -1;    // Id del comercial conectado (llega desde MainActivity)
    private int idDelegacionSesion = -1; // Id de su delegación (llega desde MainActivity)

    @Override
    protected void onCreate(Bundle savedInstanceState) { // Se ejecuta al crearse la pantalla
        super.onCreate(savedInstanceState);               // Obligatorio: llama al onCreate de la clase padre
        setContentView(R.layout.activity_agenda);                   // Carga res/layout/activity_agenda.xml

        Intent intent = getIntent();                                       // Intent con el que se abrió esta pantalla
        if (intent != null) {                                              // Comprueba que exista
            idUsuarioSesion = intent.getIntExtra("USUARIO_ID", -1);         // Lee USUARIO_ID (-1 si no llegó)
            idDelegacionSesion = intent.getIntExtra("DELEGACION_ID", -1);   // Lee DELEGACION_ID (-1 si no llegó)
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbarAgenda); // Barra superior del layout
        toolbar.setNavigationOnClickListener(v -> finish()); // La flecha atrás cierra esta pantalla y vuelve al menú
    }
}
