package com.dm3.decasportapp; // Paquete principal de la app

import android.content.Context;      // Contexto para leer textos de strings.xml
import android.graphics.Color;       // Colores para marcar los artículos agotados
import android.view.LayoutInflater;  // Convierte el XML de una fila en vistas
import android.view.View;            // Clase base de las vistas
import android.view.ViewGroup;       // Contenedor padre de las filas
import android.widget.ImageView;     // Imagen del artículo
import android.widget.TextView;      // Textos de la fila

import androidx.annotation.NonNull;                        // Parámetro que nunca es null
import androidx.recyclerview.widget.DiffUtil;              // Calcula qué filas han cambiado entre dos listas
import androidx.recyclerview.widget.ListAdapter;           // Adaptador que aplica DiffUtil en segundo plano
import androidx.recyclerview.widget.RecyclerView;          // Lista desplazable y reciclable

import com.bumptech.glide.Glide;               // Librería que descarga y cachea imágenes
import com.dm3.decasportapp.db.Producto;       // Modelo del artículo

import java.util.Objects; // Comparación segura de valores que pueden ser null

/**
 * Adaptador del catálogo: pinta cada Producto en una tarjeta (item_producto.xml).
 * Usa ListAdapter + DiffUtil: al refrescar el catálogo solo se redibujan las filas que cambian,
 * y RecyclerView reutiliza las vistas, así que la lista va fluida aunque haya muchos artículos.
 */
public class ProductoAdapter extends ListAdapter<Producto, ProductoAdapter.ProductoViewHolder> {

    // Regla que usa DiffUtil para comparar la lista antigua con la nueva
    private static final DiffUtil.ItemCallback<Producto> DIFF = new DiffUtil.ItemCallback<Producto>() {
        @Override
        public boolean areItemsTheSame(@NonNull Producto a, @NonNull Producto b) { // ¿Es el mismo artículo?
            return a.getIdProducto() == b.getIdProducto() && a.getIdDelegacion() == b.getIdDelegacion(); // Misma clave primaria
        }

        @Override
        public boolean areContentsTheSame(@NonNull Producto a, @NonNull Producto b) { // ¿Se ve igual? (si no, se redibuja la fila)
            return Objects.equals(a.getCodigo(), b.getCodigo())
                    && Objects.equals(a.getNombre(), b.getNombre())
                    && Objects.equals(a.getImagenUrl(), b.getImagenUrl())
                    && a.getPrecioVenta() == b.getPrecioVenta()
                    && a.getStockInicioSemana() == b.getStockInicioSemana();
        }
    };

    public ProductoAdapter() { // Constructor
        super(DIFF);           // Le pasa a ListAdapter la regla de comparación
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) { // Crea la vista de UNA fila (se reutiliza)
        View vista = LayoutInflater.from(parent.getContext())          // Infla el XML de la fila
                .inflate(R.layout.item_producto, parent, false);      // res/layout/item_producto.xml
        return new ProductoViewHolder(vista);                          // Envuelve la vista en un ViewHolder
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder h, int position) { // Rellena una fila con los datos de un artículo
        Producto p = getItem(position);                 // Artículo que toca pintar en esta posición
        Context ctx = h.itemView.getContext();          // Contexto para leer strings

        h.tvNombre.setText(p.getNombre());                                                     // Nombre
        h.tvCodigo.setText(ctx.getString(R.string.catalogo_codigo, p.getCodigo()));            // "Código: XXX"
        h.tvPrecio.setText(ctx.getString(R.string.catalogo_precio, p.getPrecioVenta()));       // "12,50 €"

        if (p.getStockInicioSemana() > 0) { // Hay existencias
            h.tvExistencias.setText(ctx.getString(R.string.catalogo_existencias, p.getStockInicioSemana())); // "Existencias: N"
            h.tvExistencias.setTextColor(Color.parseColor("#334E68"));                                       // Color normal
        } else {                            // Sin existencias
            h.tvExistencias.setText(ctx.getString(R.string.catalogo_agotado)); // "Agotado"
            h.tvExistencias.setTextColor(Color.parseColor("#B00020"));         // Rojo
        }

        Glide.with(ctx)                                   // Glide descarga la imagen en segundo plano y la cachea
                .load(p.getImagenUrl())                   // Dirección de la imagen (si es null o falla, se muestra el icono)
                .placeholder(android.R.drawable.ic_menu_gallery) // Icono mientras carga
                .error(android.R.drawable.ic_menu_gallery)       // Icono si no se puede cargar
                .centerCrop()                             // Recorta para llenar el cuadrado sin deformar
                .into(h.ivProducto);                      // Imagen de destino
    }

    /** Guarda las referencias a las vistas de una fila para no buscarlas (findViewById) cada vez. */
    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivProducto;   // Imagen
        final TextView tvNombre;      // Nombre
        final TextView tvCodigo;      // Código
        final TextView tvPrecio;      // Precio
        final TextView tvExistencias; // Existencias

        ProductoViewHolder(@NonNull View itemView) { // Recibe la vista de la fila
            super(itemView);                                           // Llama al constructor de RecyclerView.ViewHolder
            ivProducto = itemView.findViewById(R.id.ivProducto);       // Enlaza con el ImageView
            tvNombre = itemView.findViewById(R.id.tvNombreProducto);   // Enlaza con el nombre
            tvCodigo = itemView.findViewById(R.id.tvCodigoProducto);   // Enlaza con el código
            tvPrecio = itemView.findViewById(R.id.tvPrecioProducto);   // Enlaza con el precio
            tvExistencias = itemView.findViewById(R.id.tvExistenciasProducto); // Enlaza con las existencias
        }
    }
}
