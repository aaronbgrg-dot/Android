package com.dm3.decasportapp; // Paquete principal de la app

import android.content.Context;      // Contexto para leer textos de strings.xml
import android.graphics.Color;       // Colores para marcar los artículos agotados
import android.view.LayoutInflater;  // Convierte el XML de una fila en vistas
import android.view.View;            // Clase base de las vistas
import android.view.ViewGroup;       // Contenedor padre de las filas
import android.widget.ImageView;     // Imagen del artículo
import android.widget.TextView;      // Textos de la fila

import androidx.annotation.NonNull;                // Parámetro que nunca es null
import androidx.recyclerview.widget.RecyclerView;  // Lista desplazable y reciclable

import com.bumptech.glide.Glide;               // Librería que descarga y cachea imágenes
import com.dm3.decasportapp.db.Producto;       // Modelo del artículo

import java.util.ArrayList; // Listas
import java.util.List;      // Listas

/**
 * Adaptador de la pantalla de pedido: pinta cada artículo con sus botones - y +,
 * la cantidad elegida y el subtotal de la línea (precio x cantidad).
 * Cuando cambia una cantidad avisa a la pantalla (por el interfaz CambioListener)
 * para que recalcule el total.
 */
public class PedidoProductoAdapter extends RecyclerView.Adapter<PedidoProductoAdapter.FilaViewHolder> {

    /** La pantalla implementa esto para enterarse de que se ha cambiado una cantidad. */
    public interface CambioListener {
        void alCambiarCantidad(); // Se llama cada vez que se pulsa - o +
    }

    private final List<Producto> productos = new ArrayList<>(); // Artículos que se muestran
    private final CambioListener listener;                      // A quién avisar de los cambios
    private final PedidoEnCurso pedido = PedidoEnCurso.get();   // Pedido compartido donde se guardan las cantidades

    public PedidoProductoAdapter(CambioListener listener) { // Constructor
        this.listener = listener;                           // Guarda al que hay que avisar
    }

    /** Sustituye la lista de artículos y redibuja todo. */
    public void setProductos(List<Producto> nuevos) {
        productos.clear();        // Quita los antiguos
        productos.addAll(nuevos); // Añade los nuevos
        notifyDataSetChanged();   // Avisa a la lista de que debe redibujarse
    }

    /** Devuelve los artículos mostrados (los necesita la pantalla para calcular el total). */
    public List<Producto> getProductos() {
        return productos;
    }

    @NonNull
    @Override
    public FilaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) { // Crea la vista de UNA fila
        View vista = LayoutInflater.from(parent.getContext())             // Infla el XML de la fila
                .inflate(R.layout.item_pedido_producto, parent, false);   // res/layout/item_pedido_producto.xml
        return new FilaViewHolder(vista);                                  // Envuelve la vista en un ViewHolder
    }

    @Override
    public void onBindViewHolder(@NonNull FilaViewHolder h, int position) { // Rellena una fila con los datos de un artículo
        final Producto p = productos.get(position);  // Artículo de esta posición
        Context ctx = h.itemView.getContext();       // Contexto para leer strings

        h.tvNombre.setText(p.getNombre());                                                   // Nombre
        h.tvCodigo.setText(ctx.getString(R.string.catalogo_codigo, p.getCodigo()));          // "Código: XXX"
        h.tvPrecio.setText(ctx.getString(R.string.catalogo_precio, p.getPrecioVenta()));     // Precio unitario

        final int existencias = p.getStockInicioSemana(); // Unidades disponibles
        if (existencias > 0) {                            // Hay stock
            h.tvExistencias.setText(ctx.getString(R.string.catalogo_existencias, existencias)); // "Existencias: N"
            h.tvExistencias.setTextColor(Color.parseColor("#334E68"));                          // Color normal
        } else {                                          // Sin stock
            h.tvExistencias.setText(ctx.getString(R.string.catalogo_agotado)); // "Agotado"
            h.tvExistencias.setTextColor(Color.parseColor("#B00020"));         // Rojo
        }

        Glide.with(ctx)                                    // Descarga la imagen en segundo plano
                .load(p.getImagenUrl())                    // Dirección de la imagen (puede ser null)
                .placeholder(android.R.drawable.ic_menu_gallery) // Icono mientras carga
                .error(android.R.drawable.ic_menu_gallery)       // Icono si falla
                .centerCrop()                              // Recorta para llenar el cuadrado
                .into(h.ivProducto);                       // Imagen de destino

        pintarCantidad(h, p); // Muestra la cantidad elegida, el subtotal y activa/desactiva los botones

        // Botón "+": sube una unidad, pero sin pasar de las existencias
        h.btnMas.setOnClickListener(v -> {
            int nueva = CalculoPedido.limitar(pedido.getCantidad(p.getIdProducto()) + 1, existencias); // Cantidad +1 ajustada al stock
            pedido.setCantidad(p.getIdProducto(), nueva); // Guarda la nueva cantidad en el pedido
            pintarCantidad(h, p);                         // Actualiza esta fila
            listener.alCambiarCantidad();                 // Avisa a la pantalla para recalcular el total
        });

        // Botón "-": baja una unidad, sin bajar de 0
        h.btnMenos.setOnClickListener(v -> {
            int nueva = CalculoPedido.limitar(pedido.getCantidad(p.getIdProducto()) - 1, existencias); // Cantidad -1 ajustada a 0
            pedido.setCantidad(p.getIdProducto(), nueva); // Guarda la nueva cantidad (si es 0, se quita de las líneas)
            pintarCantidad(h, p);                         // Actualiza esta fila
            listener.alCambiarCantidad();                 // Avisa a la pantalla para recalcular el total
        });
    }

    /** Escribe en la fila la cantidad y el subtotal, y habilita o no los botones. */
    private void pintarCantidad(FilaViewHolder h, Producto p) {
        int cant = pedido.getCantidad(p.getIdProducto());  // Unidades elegidas de este artículo
        h.tvCantidad.setText(String.valueOf(cant));        // Número entre los botones
        h.tvSubtotal.setText(CalculoPedido.formatear(      // Subtotal = precio x cantidad
                CalculoPedido.subtotalCentimos(p.getPrecioVenta(), cant)));
        h.btnMenos.setEnabled(cant > 0);                                // "-" solo si hay algo que quitar
        h.btnMas.setEnabled(cant < p.getStockInicioSemana());           // "+" solo si queda stock
    }

    @Override
    public int getItemCount() { // Número de filas que tiene la lista
        return productos.size();
    }

    /** Guarda las referencias a las vistas de una fila para no buscarlas (findViewById) cada vez. */
    static class FilaViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivProducto;   // Imagen
        final TextView tvNombre;      // Nombre
        final TextView tvCodigo;      // Código
        final TextView tvPrecio;      // Precio unitario
        final TextView tvExistencias; // Existencias
        final TextView tvCantidad;    // Cantidad elegida
        final TextView tvSubtotal;    // Subtotal de la línea
        final View btnMenos;          // Botón "-"
        final View btnMas;            // Botón "+"

        FilaViewHolder(@NonNull View itemView) { // Recibe la vista de la fila
            super(itemView);                                                    // Constructor de la clase padre
            ivProducto = itemView.findViewById(R.id.ivPedidoProducto);          // Enlaza con la imagen
            tvNombre = itemView.findViewById(R.id.tvPedidoNombre);              // Enlaza con el nombre
            tvCodigo = itemView.findViewById(R.id.tvPedidoCodigo);              // Enlaza con el código
            tvPrecio = itemView.findViewById(R.id.tvPedidoPrecio);              // Enlaza con el precio
            tvExistencias = itemView.findViewById(R.id.tvPedidoExistencias);    // Enlaza con las existencias
            tvCantidad = itemView.findViewById(R.id.tvPedidoCantidad);          // Enlaza con la cantidad
            tvSubtotal = itemView.findViewById(R.id.tvPedidoSubtotal);          // Enlaza con el subtotal
            btnMenos = itemView.findViewById(R.id.btnPedidoMenos);              // Enlaza con "-"
            btnMas = itemView.findViewById(R.id.btnPedidoMas);                  // Enlaza con "+"
        }
    }
}
