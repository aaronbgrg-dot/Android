package com.dm3.decasportapp; // Indica el paquete donde está esta clase dentro del proyecto.

import android.content.Context; // Importa Context para acceder a assets y rutas de la aplicación.
import android.database.sqlite.SQLiteDatabase; // Importa SQLiteDatabase para abrir y trabajar con SQLite.
import android.database.sqlite.SQLiteOpenHelper; // Importa SQLiteOpenHelper para heredar la gestión de la BD.

import java.io.File; // Importa File para declarar y comprobar ficheros y carpetas.
import java.io.FileNotFoundException; // Importa FileNotFoundException por si no se localiza un fichero.
import java.io.FileOutputStream; // Importa FileOutputStream para escribir bytes en el fichero destino.
import java.io.IOException; // Importa IOException para controlar errores de entrada/salida.
import java.io.InputStream; // Importa InputStream para leer bytes desde assets.
import java.io.OutputStream; // Importa OutputStream para escribir bytes en el almacenamiento del móvil.

public class CargarBaseDatos extends SQLiteOpenHelper { // Declara la clase pública heredando de SQLiteOpenHelper.

    private static final String NOMBRE_BD = "BBDD.db"; // Nombre del fichero de base de datos en assets y en el móvil.
    private static final int VERSION_BD = 1; // Versión inicial de la base de datos.

    private Context context; // Guarda el contexto para poder abrir assets y obtener rutas.
    private String rutaBD; // Guarda la ruta completa donde se guardará BBDD.db en el dispositivo.

    public CargarBaseDatos(Context context) { // Constructor que recibe el contexto al crear el objeto.
        super(context, NOMBRE_BD, null, VERSION_BD); // Llama al constructor de SQLiteOpenHelper.
        this.context = context; // Guarda el contexto recibido en el atributo de la clase.
        this.rutaBD = context.getDatabasePath(NOMBRE_BD).getPath(); // Obtiene la ruta donde Android guarda la BD.
    } // Fin del constructor.

    public void copiarSiNoExiste() { // Método para copiar BBDD.db desde assets si aún no existe en el móvil.
        File archivoBD = new File(rutaBD); // Declara el fichero de destino en la ruta de la base de datos.

        if (!archivoBD.exists()) { // Comprueba si el fichero de la base de datos todavía no existe.
            archivoBD.getParentFile().mkdirs(); // Crea la carpeta padre (/databases) si todavía no existe.

            try { // Abre un bloque try-catch como en los ejemplos de clase.
                InputStream entrada = context.getAssets().open(NOMBRE_BD); // Abre BBDD.db desde assets para leerlo.
                OutputStream salida = new FileOutputStream(rutaBD); // Crea el flujo de salida hacia el fichero destino.

                int i; // Variable entera para ir guardando cada byte leído.
                while ((i = entrada.read()) != -1) { // Lee un byte hasta llegar al final del fichero (-1).
                    salida.write(i); // Escribe el byte leído en el fichero de destino.
                } // Fin del bucle de copia.

                entrada.close(); // Cierra el flujo de entrada.
                salida.close(); // Cierra el flujo de salida.
            } catch (FileNotFoundException fn) { // Captura si no se encuentra el fichero.
                fn.printStackTrace(); // Muestra el error si falta el fichero.
            } catch (IOException io) { // Captura cualquier error de entrada/salida al copiar.
                io.printStackTrace(); // Muestra el error de E/S.
            } // Fin del bloque try-catch.
        } // Fin del condicional if.
    } // Fin del método copiarSiNoExiste.

    public SQLiteDatabase abrir() { // Método que prepara y abre la base de datos en modo lectura/escritura.
        copiarSiNoExiste(); // Comprueba y copia la base de datos si todavía no existe.
        SQLiteDatabase db = SQLiteDatabase.openDatabase(rutaBD, null, SQLiteDatabase.OPEN_READWRITE); // Abre la BD.
        db.setForeignKeyConstraintsEnabled(true); // Activa las claves foráneas en SQLite.
        return db; // Devuelve la conexión abierta para hacer consultas o inserciones.
    } // Fin del método abrir.

    @Override // Indica que se sobrescribe el método onCreate de SQLiteOpenHelper.
    public void onCreate(SQLiteDatabase db) { // Se ejecuta si se crea una BD nueva desde cero.
        // Las tablas ya vienen creadas dentro de BBDD.db.
    } // Fin de onCreate.

    @Override // Indica que se sobrescribe el método onUpgrade de SQLiteOpenHelper.
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { // Se ejecuta si sube VERSION_BD.
        // Aquí pondríamos cambios si subimos la versión de la BD más adelante.
    } // Fin de onUpgrade.
} // Fin de la clase CargarBaseDatos.