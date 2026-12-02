package com.example.proyectoandroid.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "BBDD.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // TABLA DELEGACIONES
        db.execSQL("CREATE TABLE delegaciones (" +
                "id_delegacion INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL UNIQUE, " +
                "direccion TEXT NOT NULL, " +
                "telefono TEXT NOT NULL, " +
                "email TEXT NOT NULL, " +
                "latitud REAL, " +
                "longitud REAL, " +
                "logo_url TEXT)");

        // TABLA USUARIOS
        db.execSQL("CREATE TABLE usuarios (" +
                "id_usuario INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_delegacion INTEGER NOT NULL, " +
                "nombre_completo TEXT NOT NULL, " +
                "username TEXT NOT NULL UNIQUE, " +
                "password_hash TEXT NOT NULL, " +
                "email TEXT NOT NULL, " +
                "telefono TEXT NOT NULL, " +
                "activo INTEGER NOT NULL DEFAULT 1, " +
                "FOREIGN KEY (id_delegacion) REFERENCES delegaciones(id_delegacion))");

        // TABLA CLIENTES
        db.execSQL("CREATE TABLE clientes (" +
                "id_cliente INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_usuario INTEGER NOT NULL, " +
                "id_delegacion INTEGER NOT NULL, " +
                "nombre TEXT NOT NULL, " +
                "direccion TEXT NOT NULL, " +
                "telefono TEXT NOT NULL, " +
                "email TEXT NOT NULL, " +
                "tipo_cliente TEXT DEFAULT 'POTENCIAL', " +
                "email_confirmacion_enviado INTEGER DEFAULT 0, " +
                "enviado_delegacion INTEGER DEFAULT 0, " +
                "fecha_alta TEXT DEFAULT (datetime('now','localtime')), " +
                "FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario), " +
                "FOREIGN KEY (id_delegacion) REFERENCES delegaciones(id_delegacion))");

        // TABLA VISITAS
        db.execSQL("CREATE TABLE visitas (" +
                "id_visita INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_usuario INTEGER NOT NULL, " +
                "id_cliente INTEGER NOT NULL, " +
                "fecha_visita TEXT NOT NULL, " +
                "motivo TEXT, " +
                "notas TEXT, " +
                "estado TEXT DEFAULT 'PROGRAMADA', " +
                "FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario), " +
                "FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente))");

        // TABLA CATEGORIAS
        db.execSQL("CREATE TABLE categorias (" +
                "id_categoria INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL UNIQUE, " +
                "descripcion TEXT)");

        // TABLA PRODUCTOS
        db.execSQL("CREATE TABLE productos (" +
                "id_producto INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_categoria INTEGER NOT NULL, " +
                "codigo TEXT NOT NULL UNIQUE, " +
                "nombre TEXT NOT NULL, " +
                "imagen_url TEXT, " +
                "precio_venta REAL NOT NULL CHECK(precio_venta >= 0), " +
                "stock_inicio_semana INTEGER NOT NULL DEFAULT 0 CHECK(stock_inicio_semana >= 0), " +
                "fecha_actualizacion_semana TEXT, " +
                "FOREIGN KEY (id_categoria) REFERENCES categorias(id_categoria))");

        // TABLA PEDIDOS
        db.execSQL("CREATE TABLE pedidos (" +
                "id_pedido INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "numero_pedido TEXT NOT NULL UNIQUE, " +
                "id_usuario INTEGER NOT NULL, " +
                "id_cliente INTEGER NOT NULL, " +
                "id_delegacion INTEGER NOT NULL, " +
                "fecha_pedido TEXT DEFAULT (datetime('now','localtime')), " +
                "fecha_pago TEXT, " +
                "fecha_envio TEXT, " +
                "total_pedido REAL DEFAULT 0 CHECK(total_pedido >= 0), " +
                "estado TEXT DEFAULT 'PENDIENTE_ENVIO', " +
                "enviado_delegacion INTEGER DEFAULT 0, " +
                "FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario), " +
                "FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente), " +
                "FOREIGN KEY (id_delegacion) REFERENCES delegaciones(id_delegacion))");

        // TABLA DETALLE_PEDIDO
        db.execSQL("CREATE TABLE detalle_pedido (" +
                "id_detalle INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_pedido INTEGER NOT NULL, " +
                "id_producto INTEGER NOT NULL, " +
                "cantidad INTEGER NOT NULL CHECK(cantidad > 0), " +
                "precio_unitario REAL NOT NULL CHECK(precio_unitario >= 0), " +
                "subtotal REAL NOT NULL CHECK(subtotal >= 0), " +
                "FOREIGN KEY (id_pedido) REFERENCES pedidos(id_pedido), " +
                "FOREIGN KEY (id_producto) REFERENCES productos(id_producto))");

        // INDICES
        db.execSQL("CREATE INDEX idx_usuarios_delegacion ON usuarios(id_delegacion)");
        db.execSQL("CREATE INDEX idx_clientes_usuario ON clientes(id_usuario)");
        db.execSQL("CREATE INDEX idx_clientes_enviado ON clientes(enviado_delegacion)");
        db.execSQL("CREATE INDEX idx_visitas_usuario_fecha ON visitas(id_usuario, fecha_visita)");
        db.execSQL("CREATE INDEX idx_productos_categoria ON productos(id_categoria)");
        db.execSQL("CREATE INDEX idx_pedidos_usuario ON pedidos(id_usuario)");
        db.execSQL("CREATE INDEX idx_pedidos_cliente ON pedidos(id_cliente)");
        db.execSQL("CREATE INDEX idx_pedidos_enviado ON pedidos(enviado_delegacion)");
        db.execSQL("CREATE INDEX idx_detalle_pedido ON detalle_pedido(id_pedido)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Aquí implementaremos las migraciones futuras.
    }
}
