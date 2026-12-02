
package com.example.proyectoandroid.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

public class DatosPrueba {

    public static void cargar(Context context) {

        DatabaseHelper helper = new DatabaseHelper(context);
        SQLiteDatabase db = helper.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM productos",
                null
        );

        cursor.moveToFirst();
        int numeroProductos = cursor.getInt(0);
        cursor.close();

        // Evitamos introducir los mismos productos varias veces.
        if (numeroProductos > 0) {
            db.close();
            return;
        }

        db.beginTransaction();

        try {

            // Crear categorías.
            insertarCategoria(db, "Herramientas",
                    "Herramientas para trabajos profesionales");

            insertarCategoria(db, "Accesorios",
                    "Accesorios para maquinaria");

            insertarCategoria(db, "Protección",
                    "Equipamiento de protección");

            // Obtener los identificadores de las categorías.
            int herramientas = obtenerIdCategoria(db, "Herramientas");
            int accesorios = obtenerIdCategoria(db, "Accesorios");
            int proteccion = obtenerIdCategoria(db, "Protección");

            // Insertar productos.
            insertarProducto(db, herramientas, "ART001",
                    "Taladro profesional", 89.95, 15);

            insertarProducto(db, herramientas, "ART002",
                    "Llave inglesa", 24.50, 30);

            insertarProducto(db, accesorios, "ART003",
                    "Disco de corte", 12.75, 50);

            insertarProducto(db, accesorios, "ART004",
                    "Broca metálica", 8.90, 40);

            insertarProducto(db, proteccion, "ART005",
                    "Casco de seguridad", 19.95, 20);

            db.setTransactionSuccessful();

            Log.d("DATABASE_TEST", "Datos de prueba introducidos");

        } finally {
            db.endTransaction();
            db.close();
        }
    }

    private static void insertarCategoria(
            SQLiteDatabase db, String nombre, String descripcion) {

        ContentValues valores = new ContentValues();
        valores.put("nombre", nombre);
        valores.put("descripcion", descripcion);

        db.insertWithOnConflict(
                "categorias",
                null,
                valores,
                SQLiteDatabase.CONFLICT_IGNORE
        );
    }

    private static int obtenerIdCategoria(
            SQLiteDatabase db, String nombre) {

        Cursor cursor = db.rawQuery(
                "SELECT id_categoria FROM categorias WHERE nombre = ?",
                new String[]{nombre}
        );

        int id = -1;

        if (cursor.moveToFirst()) {
            id = cursor.getInt(0);
        }

        cursor.close();
        return id;
    }

    private static void insertarProducto(
            SQLiteDatabase db, int idCategoria, String codigo,
            String nombre, double precio, int stock) {

        ContentValues valores = new ContentValues();

        valores.put("id_categoria", idCategoria);
        valores.put("codigo", codigo);
        valores.put("nombre", nombre);
        valores.put("imagen_url", (String) null);
        valores.put("precio_venta", precio);
        valores.put("stock_inicio_semana", stock);
        valores.put("fecha_actualizacion_semana", (String) null);

        db.insert("productos", null, valores);
    }
}
