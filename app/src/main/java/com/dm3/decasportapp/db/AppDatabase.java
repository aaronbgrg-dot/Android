package com.dm3.decasportapp.db; // Paquete de la clase

import android.content.Context; // Contexto de Android, necesario para crear la base de datos
import android.database.Cursor;  // Resultado de una consulta (se usa para contar los productos)

import androidx.annotation.NonNull;                   // Indica que un parámetro no es null
import androidx.room.Database;                        // Marca la clase como la base de datos de Room
import androidx.room.Room;                            // Clase que construye la base de datos
import androidx.room.RoomDatabase;                    // Clase base de la que hereda toda base de datos Room
import androidx.sqlite.db.SupportSQLiteDatabase;      // Acceso directo a SQLite para ejecutar SQL a mano

// entities = tablas que tendrá la base de datos; version = número de versión del esquema.
// exportSchema = false evita que Room genere un archivo JSON con el esquema.
@Database(entities = {Delegacion.class, Usuario.class, Cliente.class, Producto.class, Visita.class}, version = 4, exportSchema = false) // version 4: se añade la tabla visitas (agenda)
public abstract class AppDatabase extends RoomDatabase { // abstract: Room genera la implementación (AppDatabase_Impl)

    public abstract UsuarioDao usuarioDao(); // Da acceso al DAO de usuarios; Room implementa este método
    public abstract ClienteDao clienteDao(); // Da acceso al DAO de clientes (partner); Room implementa este método
    public abstract DelegacionDao delegacionDao(); // Da acceso al DAO de delegaciones (nombre y email); Room implementa este método
    public abstract ProductoDao productoDao(); // Da acceso al DAO de productos (catálogo); Room implementa este método
    public abstract VisitaDao visitaDao(); // Da acceso al DAO de visitas (agenda del comercial); Room implementa este método

    private static volatile AppDatabase INSTANCE; // Única instancia de la base de datos (Singleton). volatile: visible entre hilos

    // Contraseña inicial de TODOS los usuarios (cámbiar mas adelante). Se guarda hasheada.
    private static final String PASSWORD_INICIAL = "1234"; // Contraseña provisional de los 5 usuarios
    private static final String[][] USUARIOS = {           // Lista de usuarios a crear: {nombre a mostrar, username}
            {"Xabier", "xabier", "1"},
            {"Aaron", "aaron", "2"},
            {"Ibai", "ibai", "2"},
            {"Juan", "juan", "3"},
            {"Aroa", "aroa", "1"}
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

    /** Se ejecuta al crear la base de datos y al abrirla para garantizar que existen los datos iniciales. */
    private static final RoomDatabase.Callback SEED = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            insertarDatosIniciales(db);
        }

        @Override
        public void onOpen(@NonNull SupportSQLiteDatabase db) {
            super.onOpen(db);
            insertarDatosIniciales(db);
        }

        private void insertarDatosIniciales(SupportSQLiteDatabase db) {
            // Inserta la delegación 1 si aún no existe
            db.execSQL("INSERT OR IGNORE INTO delegaciones (id_delegacion, nombre, direccion, telefono, email) " +
                    "VALUES (1, 'Delegación Bizkaia', 'Pendiente', '944007329', 'bizkaia@decasport.com')");
            db.execSQL("INSERT OR IGNORE INTO delegaciones (id_delegacion, nombre, direccion, telefono, email) " +
                    "VALUES (2, 'Delegación Gipuzkoa', 'Pendiente', '943004812', 'gipuzkoa@decasport.com')");
            db.execSQL("INSERT OR IGNORE INTO delegaciones (id_delegacion, nombre, direccion, telefono, email) " +
                    "VALUES (3, 'Delegación Araba', 'Pendiente', '945001964', 'araba@decasport.com')");
            String hash = Usuario.hash(PASSWORD_INICIAL);
            for (String[] u : USUARIOS) {
                db.execSQL("INSERT OR IGNORE INTO usuarios (id_delegacion, nombre_completo, username, password_hash, activo) " +
                        "VALUES (?, ?, ?, ?, 1)", new Object[]{Integer.parseInt(u[2]), u[0], u[1], hash});
            }

            // CATÁLOGO DE EJEMPLO: solo si la tabla productos está vacía. Sirve para ver la pantalla del catálogo
            // antes de tener API; en cuanto se sincroniza con la API REST, estos artículos se sustituyen por los reales.
            // (Cuando la API ya funcione se puede borrar todo este bloque.)
            Cursor c = db.query("SELECT COUNT(*) FROM productos"); // Cuenta cuántos artículos hay
            int total = 0;                                          // Total de artículos
            if (c.moveToFirst()) total = c.getInt(0);               // Lee el resultado
            c.close();                                              // Cierra el cursor
            if (total == 0) {                                       // Tabla vacía: inserta artículos de ejemplo
                String[] nombres = {"Balón de fútbol Pro", "Camiseta técnica running", "Zapatillas running", "Raqueta de pádel", "Mochila deportiva 30L", "Botella térmica 750ml"};
                String[] codigos = {"BAL-001", "CAM-001", "ZAP-001", "RAQ-001", "ACC-001", "ACC-002"};
                double[] precios = {19.95, 17.90, 69.90, 89.00, 29.90, 12.90};
                int[] stocks = {40, 60, 18, 0, 33, 70};
                for (int i = 0; i < nombres.length; i++) {          // Un INSERT por artículo
                    db.execSQL("INSERT INTO productos (id_producto, id_delegacion, id_categoria, codigo, nombre, imagen_url, precio_venta, stock_inicio_semana, fecha_actualizacion_semana) " +
                            "VALUES (?, 1, 1, ?, ?, NULL, ?, ?, '2026-12-07')",
                            new Object[]{i + 1, codigos[i], nombres[i], precios[i], stocks[i]});
                }
            }
        }
    };
}
