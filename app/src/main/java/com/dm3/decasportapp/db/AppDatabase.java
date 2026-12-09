package com.dm3.decasportapp.db; // Paquete de la clase

import android.content.Context; // Contexto de Android, necesario para crear la base de datos

import androidx.annotation.NonNull;                   // Indica que un parámetro no es null
import androidx.room.Database;                        // Marca la clase como la base de datos de Room
import androidx.room.Room;                            // Clase que construye la base de datos
import androidx.room.RoomDatabase;                    // Clase base de la que hereda toda base de datos Room
import androidx.sqlite.db.SupportSQLiteDatabase;      // Acceso directo a SQLite para ejecutar SQL a mano

// entities = tablas que tendrá la base de datos; version = número de versión del esquema.
// exportSchema = false evita que Room genere un archivo JSON con el esquema.
@Database(entities = {Delegacion.class, Usuario.class, Cliente.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase { // abstract: Room genera la implementación (AppDatabase_Impl)

    public abstract UsuarioDao usuarioDao(); // Da acceso al DAO de usuarios; Room implementa este método
    public abstract ClienteDao clienteDao(); // Da acceso al DAO de clientes (partner); Room implementa este método

    private static volatile AppDatabase INSTANCE; // Única instancia de la base de datos (Singleton). volatile: visible entre hilos

    // Contraseña inicial de TODOS los usuarios (cámbiar mas adelante). Se guarda hasheada.
    private static final String PASSWORD_INICIAL = "1234"; // Contraseña provisional de los 5 usuarios
    private static final String[][] USUARIOS = {           // Lista de usuarios a crear: {nombre a mostrar, username}
            {"Xabier", "xabier"},
            {"Aaron", "aaron"},
            {"Ibai", "ibai"},
            {"Juan", "juan"},
            {"Aroa", "aroa"}
    };

    public static AppDatabase getInstance(Context context) { // Método para obtener la base de datos desde cualquier Activity
        if (INSTANCE == null) {                               // Primera comprobación (rápida, sin bloqueo): ¿ya existe?
            synchronized (AppDatabase.class) {                // Bloqueo: solo un hilo a la vez entra aquí
                if (INSTANCE == null) {                       // Segunda comprobación por si otro hilo la creó mientras esperaba
                    INSTANCE = Room.databaseBuilder(          // Empieza a construir la base de datos
                                    context.getApplicationContext(), // Contexto de aplicación (evita fugas de memoria con Activities)
                                    AppDatabase.class, "BBDD.db")    // Clase de la base de datos y nombre del archivo en el móvil
                            .addCallback(SEED) // Registra el código que rellena los datos iniciales
                            .fallbackToDestructiveMigration() //borrar y recrear la base de datos local si Room detecta un cambio de versión sin migración definida.
                            .build();                         // Construye la base de datos
                }
            }
        }
        return INSTANCE; // Devuelve siempre la misma instancia
    }

    /** Se ejecuta una sola vez, cuando la base de datos se crea por primera vez. */
    private static final RoomDatabase.Callback SEED = new RoomDatabase.Callback() { // Callback: Room lo avisa en ciertos momentos
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) { // Se llama solo al crear la base de datos por primera vez
            super.onCreate(db);                                    // Llama al comportamiento original de Room
            // usuarios.id_delegacion es NOT NULL con FK, así que hace falta una delegación.
            db.execSQL("INSERT INTO delegaciones (nombre, direccion, telefono, email) " + // Inserta una delegación provisional (será la nº 1)
                    "VALUES ('Delegación Central', 'Pendiente', '000000000', 'central@decasport.com')");
            String hash = Usuario.hash(PASSWORD_INICIAL);          // Calcula el hash de "1234" una sola vez
            for (String[] u : USUARIOS) {                          // Recorre la lista de los 5 usuarios
                db.execSQL("INSERT INTO usuarios (id_delegacion, nombre_completo, username, password_hash, activo) " + // Inserta un usuario...
                        "VALUES (1, ?, ?, ?, 1)", new Object[]{u[0], u[1], hash}); // ...delegación 1, y los ? se sustituyen por nombre, username y hash
            }
        }
    };
}
