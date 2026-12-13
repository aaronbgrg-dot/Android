package com.dm3.decasportapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ResumenPedidoActivity extends AppCompatActivity {

    // Clases internas para representar los datos del resumen
    public static class LineaResumen {
        public String codigo;
        public String nombre;
        public int cantidad;
        public double precioUnitario;

        public LineaResumen(String codigo, String nombre, int cantidad, double precioUnitario) {
            this.codigo = codigo;
            this.nombre = nombre;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
        }

        public double getImporte() {
            return cantidad * precioUnitario;
        }
    }

    public static class ResumenPedidoData {
        public String numeroPedido;
        public String fecha;
        public String comercial;
        public String delegacion;
        public String partner;
        public List<LineaResumen> lineas;

        public ResumenPedidoData(String numeroPedido, String fecha, String comercial,
                                 String delegacion, String partner, List<LineaResumen> lineas) {
            this.numeroPedido = numeroPedido;
            this.fecha = fecha;
            this.comercial = comercial;
            this.delegacion = delegacion;
            this.partner = partner;
            this.lineas = lineas;
        }

        public double getTotal() {
            double suma = 0.0;
            for (LineaResumen linea : lineas) {
                if (linea.cantidad > 0) {
                    suma += linea.getImporte();
                }
            }
            return suma;
        }
    }

    private TextView tvNumeroPedido;
    private TextView tvPartner;
    private TextView tvComercial;
    private TextView tvFecha;
    private RecyclerView rvLineasResumen;
    private TextView tvTotalPedido;
    private TextView tvEstadoConfirmacion;
    private TextView tvFicheroPedidos;
    private ImageButton btnVolver;
    private Button btnModificar;
    private Button btnConfirmarPedido;
    private Button btnEnviarEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resumen_pedido);

        // Enlazar componentes del XML
        tvNumeroPedido = findViewById(R.id.tvNumeroPedido);
        tvPartner = findViewById(R.id.tvPartner);
        tvComercial = findViewById(R.id.tvComercial);
        tvFecha = findViewById(R.id.tvFecha);
        rvLineasResumen = findViewById(R.id.rvLineasResumen);
        tvTotalPedido = findViewById(R.id.tvTotalPedido);
        tvEstadoConfirmacion = findViewById(R.id.tvEstadoConfirmacion);
        tvFicheroPedidos = findViewById(R.id.tvFicheroPedidos);
        btnVolver = findViewById(R.id.btnVolver);
        btnModificar = findViewById(R.id.btnModificar);
        btnConfirmarPedido = findViewById(R.id.btnConfirmarPedido);
        btnEnviarEmail = findViewById(R.id.btnEnviarEmail);

        // Cargar datos de prueba por ahora
        ResumenPedidoData pedidoActual = cargarPedidoPrueba();
        pintarResumen(pedidoActual);

        // Botones de volver y modificar -> regresan a la pantalla anterior
        btnVolver.setOnClickListener(v -> finish());
        btnModificar.setOnClickListener(v -> finish());

        // Botón Confirmar pedido
        btnConfirmarPedido.setOnClickListener(v -> {
            tvEstadoConfirmacion.setText(
                    "Pedido " + pedidoActual.numeroPedido + " confirmado (" + formatearEuros(pedidoActual.getTotal()) + ")."
            );
            tvEstadoConfirmacion.setVisibility(View.VISIBLE);
            btnConfirmarPedido.setEnabled(false);
        });

        // Botón Enviar por email
        btnEnviarEmail.setOnClickListener(v -> {
            tvEstadoConfirmacion.setText(
                    "Preparado envío a delegación (" + pedidoActual.delegacion + ")."
            );
            tvEstadoConfirmacion.setVisibility(View.VISIBLE);
        });
    }

    private ResumenPedidoData cargarPedidoPrueba() {
        List<LineaResumen> lista = new ArrayList<>();
        lista.add(new LineaResumen("BAL-001", "Balón de fútbol Pro", 2, 19.95));
        lista.add(new LineaResumen("ACC-002", "Botella térmica 750ml", 1, 12.90));
        lista.add(new LineaResumen("CAM-001", "Camiseta técnica running", 0, 17.90)); // No saldrá porque es 0

        return new ResumenPedidoData(
                "PED-2026-001",
                "13/12/2026",
                "comercial01",
                "Donostia",
                "Partner 1",
                lista
        );
    }

    private void pintarResumen(ResumenPedidoData pedido) {
        tvNumeroPedido.setText("Pedido nº " + pedido.numeroPedido);
        tvPartner.setText("Partner: " + pedido.partner);
        tvComercial.setText("Comercial: " + pedido.comercial + " · Delegación " + pedido.delegacion);
        tvFecha.setText("Fecha del pedido: " + pedido.fecha);
        tvFicheroPedidos.setText("📄 pedidos_2026-12-13.json");

        // Filtrar solo los artículos con cantidad > 0
        List<LineaResumen> lineasActivas = new ArrayList<>();
        for (LineaResumen linea : pedido.lineas) {
            if (linea.cantidad > 0) {
                lineasActivas.add(linea);
            }
        }

        rvLineasResumen.setLayoutManager(new LinearLayoutManager(this));
        rvLineasResumen.setAdapter(new LineasResumenAdapter(lineasActivas));

        tvTotalPedido.setText(formatearEuros(pedido.getTotal()));
    }

    private String formatearEuros(double importe) {
        return String.format(Locale.GERMANY, "%.2f €", importe);
    }

    // Adaptador para pintar cada fila de artículo
    private static class LineasResumenAdapter extends RecyclerView.Adapter<LineasResumenAdapter.LineaViewHolder> {

        private final List<LineaResumen> items;

        public LineasResumenAdapter(List<LineaResumen> items) {
            this.items = items;
        }

        static class LineaViewHolder extends RecyclerView.ViewHolder {
            TextView tvArticuloCantidad;
            TextView tvCodigoPrecio;
            TextView tvImporteLinea;

            public LineaViewHolder(@NonNull View itemView) {
                super(itemView);
                tvArticuloCantidad = itemView.findViewById(R.id.tvArticuloCantidad);
                tvCodigoPrecio = itemView.findViewById(R.id.tvCodigoPrecio);
                tvImporteLinea = itemView.findViewById(R.id.tvImporteLinea);
            }
        }

        @NonNull
        @Override
        public LineaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_linea_resumen, parent, false);
            return new LineaViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull LineaViewHolder holder, int position) {
            LineaResumen linea = items.get(position);
            holder.tvArticuloCantidad.setText(linea.nombre + " × " + linea.cantidad);
            holder.tvCodigoPrecio.setText(
                    "Cód. " + linea.codigo + " · " + String.format(Locale.GERMANY, "%.2f", linea.precioUnitario) + " €/ud"
            );
            holder.tvImporteLinea.setText(
                    String.format(Locale.GERMANY, "%.2f €", linea.getImporte())
            );
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
    }
}