package com.dm3.decasportapp; // Paquete principal de la app

import android.content.Intent;     // Intent: mensaje para abrir otra pantalla
import android.os.Bundle;          // Bundle: datos guardados del estado de la Activity
import android.view.View;          // Clase base de todos los elementos visuales
import android.widget.Button;      // Botón
import android.widget.EditText;    // Caja de texto editable
import android.widget.TextView;    // Etiqueta de texto

import androidx.activity.EdgeToEdge;           // Dibuja la app hasta los bordes de la pantalla
import androidx.appcompat.app.AppCompatActivity; // Clase base de las pantallas (Activities)
import androidx.core.graphics.Insets;          // Márgenes ocupados por las barras del sistema
import androidx.core.view.ViewCompat;          // Utilidades de compatibilidad para vistas
import androidx.core.view.WindowInsetsCompat;  // Información de las barras del sistema (estado, navegación)

import com.dm3.decasportapp.db.AppDatabase; // Nuestra base de datos Room
import com.dm3.decasportapp.db.Usuario;     // La entidad Usuario

public class LoginActivity extends AppCompatActivity { // Pantalla de login; hereda de AppCompatActivity

    private EditText etUsuario;  // Caja donde se escribe el usuario
    private EditText etPassword; // Caja donde se escribe la contraseña
    private TextView tvError;    // Texto rojo para mostrar errores
    private Button btnLogin;     // Botón "Entrar"

    @Override
    protected void onCreate(Bundle savedInstanceState) { // Se ejecuta al crearse la pantalla
        super.onCreate(savedInstanceState);               // Obligatorio: llama al onCreate de la clase padre
        EdgeToEdge.enable(this);                          // Activa el modo pantalla completa (bajo las barras del sistema)
        setContentView(R.layout.activity_login);          // Carga el diseño res/layout/activity_login.xml
        final int pad = (int) (32 * getResources().getDisplayMetrics().density); // Convierte 32dp a píxeles (mismo padding que el layout)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> { // Cuando se conozcan las barras del sistema...
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()); // ...obtiene el tamaño de esas barras
            v.setPadding(systemBars.left + pad, systemBars.top + pad, systemBars.right + pad, systemBars.bottom + pad); // Aplica padding = barras + 32dp para no quedar tapado
            return insets; // Devuelve los insets para que el sistema siga con ellos
        });

        etUsuario = findViewById(R.id.etUsuario);   // Enlaza la variable con el EditText del layout por su id
        etPassword = findViewById(R.id.etPassword); // Igual con la contraseña
        tvError = findViewById(R.id.tvError);       // Igual con el texto de error
        btnLogin = findViewById(R.id.btnLogin);     // Igual con el botón

        btnLogin.setOnClickListener(new View.OnClickListener() { // Define qué pasa al pulsar el botón
            @Override
            public void onClick(View v) { // Se ejecuta en cada pulsación
                intentarLogin();          // Llama al método que valida las credenciales
            }
        });
    }

    private void intentarLogin() { // Comprueba usuario y contraseña
        final String username = etUsuario.getText().toString().trim().toLowerCase(); // Lee el usuario, quita espacios y pasa a minúsculas
        final String password = etPassword.getText().toString();                      // Lee la contraseña tal cual

        if (username.isEmpty() || password.isEmpty()) {       // Si falta alguno de los dos...
            mostrarError(getString(R.string.login_vacio));    // ...muestra el aviso de campos vacíos
            return;                                           // ...y sale sin consultar la base de datos
        }

        tvError.setVisibility(View.GONE); // Oculta el error anterior, si lo había
        btnLogin.setEnabled(false);       // Desactiva el botón mientras se comprueba (evita pulsaciones dobles)

        // Room no permite consultas en el hilo principal: se hace en un hilo aparte.
        new Thread(new Runnable() { // Crea un hilo secundario
            @Override
            public void run() {     // Código que se ejecuta en ese hilo
                final Usuario usuario = AppDatabase.getInstance(LoginActivity.this) // Obtiene la base de datos
                        .usuarioDao()                                               // Accede al DAO de usuarios
                        .login(username, Usuario.hash(password));                   // Busca usuario + hash de la contraseña; devuelve Usuario o null

                runOnUiThread(new Runnable() { // Vuelve al hilo principal: solo él puede tocar la interfaz
                    @Override
                    public void run() {
                        btnLogin.setEnabled(true);  // Reactiva el botón
                        if (usuario != null) {      // Si se encontró el usuario: credenciales correctas
                            // Intent explícito hacia la pantalla principal, con extras
                            Intent intent = new Intent(LoginActivity.this, MainActivity.class); // Intent de esta pantalla a MainActivity
                            intent.putExtra("USUARIO_ID", usuario.idUsuario);        // Adjunta el id del usuario
                            intent.putExtra("NOMBRE", usuario.nombreCompleto);       // Adjunta su nombre
                            intent.putExtra("DELEGACION_ID", usuario.idDelegacion);  // Adjunta su delegación
                            startActivity(intent); // Abre MainActivity
                            finish(); // para que "atrás" no vuelva al login
                        } else {                                         // Si no se encontró: credenciales incorrectas
                            mostrarError(getString(R.string.login_error)); // Muestra "Usuario o contraseña incorrectos"
                            etPassword.setText("");                        // Vacía la contraseña para reintentar
                        }
                    }
                });
            }
        }).start(); // Arranca el hilo
    }

    private void mostrarError(String mensaje) { // Muestra un mensaje de error en pantalla
        tvError.setText(mensaje);               // Pone el texto del error
        tvError.setVisibility(View.VISIBLE);    // Hace visible el TextView (estaba GONE)
    }
}
