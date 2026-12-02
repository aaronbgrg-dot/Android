package com.example.proyectoandroid;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import com.example.proyectoandroid.database.DatabaseHelper;
public class DatabaseTest {

    public static void comprobarBaseDatos(Context context) {

        DatabaseHelper helper = new DatabaseHelper(context);
        SQLiteDatabase db = helper.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT p.nombre, p.precio_venta, c.nombre " +
                        "FROM productos p " +
                        "INNER JOIN categorias c " +
                        "ON p.id_categoria = c.id_categoria",
                null
        );

        while (cursor.moveToNext()) {
            String nombre = cursor.getString(0);
            double precio = cursor.getDouble(1);
            String categoria = cursor.getString(2);

            Log.d("PRODUCTOS_TEST",
                    nombre + " | " + precio + " € | " + categoria);
        }

        cursor.close();
        db.close();
    }
}