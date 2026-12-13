package com.dm3.decasportapp; // Mismo paquete que vuestras Activities.

import android.content.Context; // Permite acceder al almacenamiento interno de la app.
import java.io.File; // Representa carpetas y archivos en disco.
import java.io.FileOutputStream; // Flujo de escritura hacia el archivo.
import java.io.IOException; // Excepción de entrada/salida.
import java.io.OutputStreamWriter; // Convierte caracteres a bytes UTF-8 al escribir.
import java.io.PrintWriter; // Escribe el texto JSON en el archivo.
import java.nio.charset.StandardCharsets; // Codificación UTF-8.

public class AccesoDatosPedidos { // Clase de acceso a datos para ficheros JSON de pedidos.

    private static final String CARPETA_PEDIDOS = "pedidos"; // Subcarpeta dentro de files/.

    public static File prepararCarpeta(Context context) { // Crea la carpeta si no existe y la devuelve.
        File carpeta = new File(context.getFilesDir(), CARPETA_PEDIDOS); // Ruta interna de la app.
        if (!carpeta.exists()) { // Comprueba si ya existe.
            carpeta.mkdirs(); // Crea la carpeta si no existe.
        } // Cierra el if.
        return carpeta; // Devuelve la carpeta.
    } // Fin de prepararCarpeta.

    // Crea un archivo .json nuevo por cada pedido dentro de la carpeta "pedidos"
    public static File guardarNuevoPedidoJson(Context context,
                                              String nombreFichero,
                                              String contenidoJson)
            throws IOException { // Escribe el JSON en un fichero nuevo y devuelve su File.

        File carpeta = prepararCarpeta(context); // Asegura que exista la carpeta "pedidos".
        File fichero = new File(carpeta, nombreFichero); // Apunta al nuevo archivo .json de este pedido.

        try (PrintWriter pw = new PrintWriter( // Abre el archivo en UTF-8 y lo cierra automáticamente.
                new OutputStreamWriter(new FileOutputStream(fichero, false), StandardCharsets.UTF_8))) {
            pw.print(contenidoJson); // Escribe el contenido JSON del pedido.
            pw.flush(); // Asegura que se vacíe el búfer.
        } // Cierra el try-with-resources de escritura.

        return fichero; // Devuelve el archivo .json creado.
    } // Fin de guardarNuevoPedidoJson.
} // Fin de AccesoDatosPedidos.