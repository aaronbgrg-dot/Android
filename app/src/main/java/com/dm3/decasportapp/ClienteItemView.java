package com.dm3.decasportapp; // Paquete donde se encuentra esta clase dentro del proyecto

import android.view.LayoutInflater; // Convierte un archivo XML de diseño en una View usable en Java
import android.view.View; // Clase base de cualquier elemento visual en pantalla
import android.view.ViewGroup; // Contenedor de vistas (por ejemplo, el RecyclerView padre)
import android.widget.ImageButton; // Botón con icono (editar / eliminar)
import android.widget.TextView; // Elemento de texto en pantalla

import androidx.annotation.NonNull; // Indica que un parámetro o valor no debe ser null
import androidx.recyclerview.widget.RecyclerView; // Componente de lista reciclable y eficiente

import com.dm3.decasportapp.db.Cliente; // Entidad Cliente de la base de datos Room

import java.util.ArrayList; // Implementación dinámica de lista
import java.util.List; // Interfaz genérica para listas de objetos

// Clase que gestiona la vista de cada fila de Cliente dentro del RecyclerView
public class ClienteItemView extends RecyclerView.Adapter<ClienteItemView.ClienteFilaHolder> {

    // Interfaz para avisar a la Activity cuando se pulsa editar o eliminar en una fila
    public interface OnClienteActionListener {
        void onEditar(Cliente cliente); // Se ejecuta al pulsar el botón de editar de ese cliente
        void onEliminar(Cliente cliente); // Se ejecuta al pulsar el botón de eliminar de ese cliente
    }

    private final List<Cliente> lista = new ArrayList<>(); // Lista interna de clientes que se están mostrando
    private final OnClienteActionListener listener; // Referencia a quien escucha los clics (la Activity)

    // Constructor: recibe el listener que responderá a las acciones de cada fila
    public ClienteItemView(OnClienteActionListener listener) {
        this.listener = listener; // Guarda el listener para usarlo cuando haya clics
    }

    // Reemplaza los datos actuales de la lista y pide al RecyclerView que se vuelva a pintar
    public void setClientes(List<Cliente> nuevosClientes) {
        lista.clear(); // Vacía la lista anterior para no duplicar elementos
        if (nuevosClientes != null) { // Comprueba que la nueva lista no sea nula
            lista.addAll(nuevosClientes); // Añade todos los clientes recibidos
        }
        notifyDataSetChanged(); // Notifica al RecyclerView que los datos han cambiado
    }

    @NonNull // El ViewHolder devuelto nunca será null
    @Override // Sobrescribe el método del RecyclerView que crea la vista de una fila nueva
    public ClienteFilaHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()) // Obtiene el inflador desde el contexto del padre
                .inflate(R.layout.item_cliente_partner, parent, false); // Infla el XML de una fila sin adjuntarlo aún
        return new ClienteFilaHolder(view); // Crea y devuelve el holder con las vistas de esa fila ya localizadas
    }

    @Override // Sobrescribe el método que rellena una fila con los datos de la posición indicada
    public void onBindViewHolder(@NonNull ClienteFilaHolder holder, int position) {
        Cliente cliente = lista.get(position); // Obtiene el objeto Cliente correspondiente a esta fila

        // Recupera teléfono y email evitando null si el campo está vacío en la BD
        int telValor = cliente.getTelefono();
        String telefono = telValor > 0 ? String.valueOf(telValor) : "";
        String email = cliente.getEmail() != null ? cliente.getEmail() : "";

        holder.tvNombreItem.setText(cliente.getNombre()); // Escribe el nombre del cliente en la fila
        holder.tvTelefonoItem.setText(telefono); // Escribe el teléfono en su propio TextView
        holder.tvEmailItem.setText(email); // Escribe el email en su propio TextView

        holder.btnEditarItem.setOnClickListener(v -> { // Configura el clic del botón editar
            if (listener != null) { // Evita errores si no hay listener asignado
                listener.onEditar(cliente); // Avisa a la Activity para cargar/editar este cliente
            }
        });

        holder.btnEliminarItem.setOnClickListener(v -> { // Configura el clic del botón eliminar
            if (listener != null) { // Evita errores si no hay listener asignado
                listener.onEliminar(cliente); // Avisa a la Activity para borrar este cliente
            }
        });
    }

    @Override // Devuelve cuántos elementos hay en total en la lista
    public int getItemCount() {
        return lista.size(); // Cantidad de clientes cargados actualmente
    }

    // Clase interna que guarda las referencias a las vistas de una sola fila para reutilizarlas
    static class ClienteFilaHolder extends RecyclerView.ViewHolder {
        TextView tvNombreItem; // Texto del nombre del cliente/partner
        TextView tvTelefonoItem; // Texto del teléfono del cliente/partner
        TextView tvEmailItem; // Texto del email del cliente/partner
        ImageButton btnEditarItem; // Botón con icono de editar
        ImageButton btnEliminarItem; // Botón con icono de eliminar

        ClienteFilaHolder(@NonNull View itemView) { // Recibe la vista raíz de item_cliente_partner.xml
            super(itemView); // Pasa la vista a la clase base RecyclerView.ViewHolder
            tvNombreItem = itemView.findViewById(R.id.tvNombreItem); // Busca el TextView del nombre
            tvTelefonoItem = itemView.findViewById(R.id.tvTelefonoItem); // Busca el TextView del teléfono
            tvEmailItem = itemView.findViewById(R.id.tvEmailItem); // Busca el TextView del email
            btnEditarItem = itemView.findViewById(R.id.btnEditarItem); // Busca el botón de editar
            btnEliminarItem = itemView.findViewById(R.id.btnEliminarItem); // Busca el botón de eliminar
        }
    }
}