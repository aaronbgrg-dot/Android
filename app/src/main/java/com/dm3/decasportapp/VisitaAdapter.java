package com.dm3.decasportapp; // Paquete principal de la app

import android.view.LayoutInflater; // Convierte un layout XML en vistas
import android.view.View;           // Clase base de las vistas
import android.view.ViewGroup;      // Contenedor de vistas (el RecyclerView)
import android.widget.ImageButton;  // Botón con icono
import android.widget.TextView;     // Etiqueta de texto

import androidx.annotation.NonNull;                  // Parámetros que nunca son null
import androidx.recyclerview.widget.RecyclerView;    // Lista reciclable

import com.dm3.decasportapp.db.Visita;            // Fila de la tabla visitas
import com.dm3.decasportapp.db.VisitaConCliente;  // Visita + nombre y tipo del partner

import java.time.LocalDate;                  // Fecha sin hora
import java.time.format.DateTimeFormatter;   // Para mostrar la fecha como dd/MM/yyyy
import java.util.ArrayList;                  // Lista dinámica
import java.util.List;                       // Interfaz de lista

/**
 * Adaptador de la lista de la agenda: pinta cada visita con el layout item_visita.xml
 * y avisa a AgendaActivity cuando se pulsa "cambiar estado" o "borrar".
 */
public class VisitaAdapter extends RecyclerView.Adapter<VisitaAdapter.VisitaViewHolder> {

    /** Lo que la pantalla quiere hacer cuando se pulsan los botones de una visita. */
    public interface AccionesVisita {
        void cambiarEstado(VisitaConCliente item); // Botón del check
        void borrar(VisitaConCliente item);        // Botón de la papelera
    }

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy"); // Fecha para mostrar

    private final List<VisitaConCliente> visitas = new ArrayList<>(); // Visitas que se muestran
    private final AccionesVisita acciones;                              // Quién recibe los clics

    public VisitaAdapter(AccionesVisita acciones) { // Constructor
        this.acciones = acciones; // Guarda quién recibe los clics
    }

    /** Sustituye la lista entera y repinta. */
    public void setVisitas(List<VisitaConCliente> nuevas) {
        visitas.clear();          // Vacía la lista anterior
        visitas.addAll(nuevas);   // Copia las nuevas
        notifyDataSetChanged();   // Avisa al RecyclerView de que repinte todo
    }

    @NonNull
    @Override
    public VisitaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) { // Crea una fila vacía
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_visita, parent, false); // Infla item_visita.xml
        return new VisitaViewHolder(vista); // Devuelve el contenedor de la fila
    }

    @Override
    public void onBindViewHolder(@NonNull VisitaViewHolder h, int position) { // Rellena una fila con su visita
        VisitaConCliente item = visitas.get(position); // Visita de esta posición
        Visita v = item.visita;                        // Datos de la tabla visitas

        h.tvHora.setText(v.hora);                                                   // Hora (HH:mm)
        h.tvFecha.setText(LocalDate.parse(v.fecha).format(FORMATO_FECHA));          // yyyy-MM-dd -> dd/MM/yyyy
        h.tvPartner.setText(item.nombreCliente);                                    // Nombre del partner
        h.tvTipo.setText("POTENCIAL".equals(item.tipoCliente)                       // Tipo de partner
                ? R.string.agenda_tipo_potencial : R.string.agenda_tipo_fidelizado);

        boolean hayNotas = v.notas != null && !v.notas.trim().isEmpty(); // ¿Tiene notas?
        h.tvNotas.setVisibility(hayNotas ? View.VISIBLE : View.GONE);   // Si no tiene, se oculta la línea
        h.tvNotas.setText(hayNotas ? v.notas : "");                     // Texto de las notas

        boolean realizada = Visita.ESTADO_REALIZADA.equals(v.estado); // ¿Está hecha?
        h.tvEstado.setText(realizada ? R.string.agenda_estado_realizada : R.string.agenda_estado_pendiente); // Texto del estado
        h.tvEstado.setTextColor(realizada ? 0xFF1D6B3A : 0xFF8A3A0B);       // Verde si hecha, naranja si pendiente
        h.tvEstado.setBackgroundColor(realizada ? 0xFFE3F2E8 : 0xFFFCEBDD); // Fondo suave del mismo color
        h.itemView.setAlpha(realizada ? 0.7f : 1f);                          // Las realizadas se ven un poco apagadas
        h.btnEstado.setImageResource(realizada                               // Icono del botón según el estado
                ? android.R.drawable.checkbox_on_background
                : android.R.drawable.checkbox_off_background);

        h.btnEstado.setOnClickListener(b -> acciones.cambiarEstado(item)); // Clic en el check
        h.btnBorrar.setOnClickListener(b -> acciones.borrar(item));        // Clic en la papelera
    }

    @Override
    public int getItemCount() { // Cuántas filas hay
        return visitas.size();
    }

    /** Guarda las vistas de una fila para no buscarlas cada vez (findViewById es lento). */
    static class VisitaViewHolder extends RecyclerView.ViewHolder {
        final TextView tvHora, tvFecha, tvPartner, tvTipo, tvNotas, tvEstado; // Textos de la fila
        final ImageButton btnEstado, btnBorrar;                                // Botones de la fila

        VisitaViewHolder(@NonNull View v) {
            super(v);
            tvHora = v.findViewById(R.id.tvHoraVisita);
            tvFecha = v.findViewById(R.id.tvFechaVisita);
            tvPartner = v.findViewById(R.id.tvPartnerVisita);
            tvTipo = v.findViewById(R.id.tvTipoVisita);
            tvNotas = v.findViewById(R.id.tvNotasVisita);
            tvEstado = v.findViewById(R.id.tvEstadoVisita);
            btnEstado = v.findViewById(R.id.btnEstadoVisita);
            btnBorrar = v.findViewById(R.id.btnBorrarVisita);
        }
    }
}
