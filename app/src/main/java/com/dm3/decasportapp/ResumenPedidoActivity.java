package com.dm3.decasportapp; // Paquete principal donde vive esta actividad dentro del proyecto.

import android.os.Bundle; // Guarda y restaura el estado de la pantalla al crearse o recrearse.
import android.view.LayoutInflater; // Convierte un archivo XML de diseño en una vista usable en código.
import android.view.View; // Clase base de cualquier elemento visual (botones, textos, contenedores).
import android.view.ViewGroup; // Contenedor que agrupa vistas hijas (como un RecyclerView).
import android.widget.Button; // Botón estándar de Android.
import android.widget.ImageButton; // Botón que muestra un icono (como la flecha de volver).
import android.widget.TextView; // Elemento visual para mostrar texto en pantalla.
import androidx.annotation.NonNull; // Indica que un parámetro o valor no debe ser nulo.
import androidx.appcompat.app.AppCompatActivity; // Clase base de pantallas compatibles en Android.
import androidx.recyclerview.widget.LinearLayoutManager; // Coloca los elementos del RecyclerView en lista vertical.
import androidx.recyclerview.widget.RecyclerView; // Lista reciclable eficiente para mostrar filas de datos.
import java.util.ArrayList; // Implementación de lista dinámica que crece según se añaden elementos.
import java.util.List; // Interfaz genérica para trabajar con colecciones ordenadas.
import java.util.Locale; // Permite formatear números y monedas según una configuración regional.

public class ResumenPedidoActivity extends AppCompatActivity { // Define la pantalla de resumen del pedido.

    // Clases internas para representar los datos del resumen
    public static class LineaResumen { // Representa una fila o artículo dentro del pedido.
        public String codigo; // Código identificador del artículo (ej. BAL-001).
        public String nombre; // Nombre descriptivo del artículo.
        public int cantidad; // Unidades pedidas de este artículo.
        public double precioUnitario; // Precio de una sola unidad en euros.

        public LineaResumen(String codigo, String nombre, int cantidad, double precioUnitario) { // Constructor de la línea.
            this.codigo = codigo; // Guarda el código recibido.
            this.nombre = nombre; // Guarda el nombre recibido.
            this.cantidad = cantidad; // Guarda la cantidad pedida.
            this.precioUnitario = precioUnitario; // Guarda el precio unitario.
        } // Fin del constructor de LineaResumen.

        public double getImporte() { // Calcula el importe total de esta línea.
            return cantidad * precioUnitario; // Multiplica unidades por precio unitario.
        } // Fin de getImporte.
    } // Fin de LineaResumen.

    public static class ResumenPedidoData { // Agrupa los datos generales del pedido y sus líneas.
        public String numeroPedido; // Código o número de pedido (ej. PED-2026-001).
        public String fecha; // Fecha en la que se realiza el pedido.
        public String comercial; // Nombre o código del comercial que gestiona el pedido.
        public String delegacion; // Delegación asociada al pedido.
        public String partner; // Cliente o partner al que va dirigido el pedido.
        public List<LineaResumen> lineas; // Lista de artículos incluidos en el pedido.

        public ResumenPedidoData(String numeroPedido, String fecha, String comercial, // Constructor con cabecera y líneas.
                                 String delegacion, String partner, List<LineaResumen> lineas) { // Parámetros del pedido.
            this.numeroPedido = numeroPedido; // Asigna el número de pedido.
            this.fecha = fecha; // Asigna la fecha.
            this.comercial = comercial; // Asigna el comercial.
            this.delegacion = delegacion; // Asigna la delegación.
            this.partner = partner; // Asigna el partner.
            this.lineas = lineas; // Asigna la lista de líneas del pedido.
        } // Fin del constructor de ResumenPedidoData.

        public double getTotal() { // Suma el importe total del pedido.
            double suma = 0.0; // Acumulador inicializado en cero.
            for (LineaResumen linea : lineas) { // Recorre cada línea del pedido.
                if (linea.cantidad > 0) { // Solo suma artículos con cantidad mayor que cero.
                    suma += linea.getImporte(); // Añade el importe de la línea al total.
                } // Cierra el filtro de cantidad positiva.
            } // Cierra el bucle sobre las líneas.
            return suma; // Devuelve el importe total calculado.
        } // Fin de getTotal.
    } // Fin de ResumenPedidoData.

    private TextView tvNumeroPedido; // Texto donde se muestra el número de pedido.
    private TextView tvPartner; // Texto donde se muestra el partner.
    private TextView tvComercial; // Texto donde se muestra el comercial y la delegación.
    private TextView tvFecha; // Texto donde se muestra la fecha del pedido.
    private RecyclerView rvLineasResumen; // Lista donde se pintan los artículos con cantidad mayor que cero.
    private TextView tvTotalPedido; // Texto donde se muestra el importe total acumulado.
    private TextView tvEstadoConfirmacion; // Texto de aviso al confirmar o preparar envío.
    private TextView tvFicheroPedidos; // Texto que indica el fichero JSON asociado.
    private ImageButton btnVolver; // Botón de la barra superior para retroceder.
    private Button btnModificar; // Botón para volver atrás y modificar el pedido.
    private Button btnConfirmarPedido; // Botón para confirmar el pedido.
    private Button btnEnviarEmail; // Botón para preparar el envío por correo a delegación.

    @Override // Indica que se sobrescribe el método de inicio del ciclo de vida de la Activity.
    protected void onCreate(Bundle savedInstanceState) { // Se ejecuta al crear la pantalla.
        super.onCreate(savedInstanceState); // Ejecuta la inicialización base de AppCompatActivity.
        setContentView(R.layout.activity_resumen_pedido); // Infla y asigna el layout XML de esta pantalla.

        // Enlazar componentes del XML
        tvNumeroPedido = findViewById(R.id.tvNumeroPedido); // Conecta la variable con su TextView en el XML.
        tvPartner = findViewById(R.id.tvPartner); // Conecta la variable con el TextView del partner.
        tvComercial = findViewById(R.id.tvComercial); // Conecta la variable con el TextView del comercial.
        tvFecha = findViewById(R.id.tvFecha); // Conecta la variable con el TextView de la fecha.
        rvLineasResumen = findViewById(R.id.rvLineasResumen); // Conecta la variable con el RecyclerView.
        tvTotalPedido = findViewById(R.id.tvTotalPedido); // Conecta la variable con el TextView del total.
        tvEstadoConfirmacion = findViewById(R.id.tvEstadoConfirmacion); // Conecta la variable con el mensaje de estado.
        tvFicheroPedidos = findViewById(R.id.tvFicheroPedidos); // Conecta la variable con el texto del fichero.
        btnVolver = findViewById(R.id.btnVolver); // Conecta la variable con el botón volver.
        btnModificar = findViewById(R.id.btnModificar); // Conecta la variable con el botón modificar.
        btnConfirmarPedido = findViewById(R.id.btnConfirmarPedido); // Conecta la variable con el botón confirmar.
        btnEnviarEmail = findViewById(R.id.btnEnviarEmail); // Conecta la variable con el botón enviar por email.

        // Cargar datos de prueba por ahora
        ResumenPedidoData pedidoActual = cargarPedidoPrueba(); // Obtiene un pedido de ejemplo para probar la vista.
        pintarResumen(pedidoActual); // Rellena todos los campos y la lista con los datos del pedido.

        // Botones de volver y modificar -> regresan a la pantalla anterior
        btnVolver.setOnClickListener(v -> finish()); // Cierra esta Activity al pulsar volver.
        btnModificar.setOnClickListener(v -> finish()); // Cierra esta Activity al pulsar modificar.

        // Botón Confirmar pedido
        btnConfirmarPedido.setOnClickListener(v -> { // Define qué ocurre al pulsar Confirmar pedido.
            tvEstadoConfirmacion.setText( // Escribe el mensaje de confirmación con número y total.
                    "Pedido " + pedidoActual.numeroPedido + " confirmado (" + formatearEuros(pedidoActual.getTotal()) + ")." // Texto del aviso.
            ); // Cierra setText.
            tvEstadoConfirmacion.setVisibility(View.VISIBLE); // Hace visible el TextView de confirmación.
            btnConfirmarPedido.setEnabled(false); // Deshabilita el botón para evitar confirmarlo dos veces seguidas.
        }); // Cierra el listener de btnConfirmarPedido.

        // Botón Enviar por email
        btnEnviarEmail.setOnClickListener(v -> { // Define qué ocurre al pulsar Enviar por email.
            tvEstadoConfirmacion.setText( // Muestra un aviso indicando la delegación de destino.
                    "Preparado envío a delegación (" + pedidoActual.delegacion + ")." // Texto del aviso de envío.
            ); // Cierra setText.
            tvEstadoConfirmacion.setVisibility(View.VISIBLE); // Hace visible el TextView de estado.
        }); // Cierra el listener de btnEnviarEmail.
    } // Fin de onCreate.

    private ResumenPedidoData cargarPedidoPrueba() { // Crea datos ficticios temporales para probar la pantalla.
        List<LineaResumen> lista = new ArrayList<>(); // Crea la lista de artículos de prueba.
        lista.add(new LineaResumen("BAL-001", "Balón de fútbol Pro", 2, 19.95)); // Añade artículo con cantidad 2.
        lista.add(new LineaResumen("ACC-002", "Botella térmica 750ml", 1, 12.90)); // Añade artículo con cantidad 1.
        lista.add(new LineaResumen("CAM-001", "Camiseta técnica running", 0, 17.90)); // No saldrá porque es 0 // Artículo con cantidad 0 que se filtrará.

        return new ResumenPedidoData( // Devuelve el objeto completo con cabecera y líneas de ejemplo.
                "PED-2026-001", // Número de pedido de prueba.
                "13/12/2026", // Fecha de prueba.
                "comercial01", // Comercial de prueba.
                "Donostia", // Delegación de prueba.
                "Partner 1", // Partner de prueba.
                lista // Lista de líneas creada arriba.
        ); // Cierra el return.
    } // Fin de cargarPedidoPrueba.

    private void pintarResumen(ResumenPedidoData pedido) { // Vuelca los datos de un pedido en la interfaz.
        tvNumeroPedido.setText("Pedido nº " + pedido.numeroPedido); // Muestra el número de pedido.
        tvPartner.setText("Partner: " + pedido.partner); // Muestra el nombre del partner.
        tvComercial.setText("Comercial: " + pedido.comercial + " · Delegación " + pedido.delegacion); // Muestra comercial y delegación.
        tvFecha.setText("Fecha del pedido: " + pedido.fecha); // Muestra la fecha del pedido.
        tvFicheroPedidos.setText("📄 pedidos_2026-12-13.json"); // Muestra el nombre del archivo JSON de referencia.

        // Filtrar solo los artículos con cantidad > 0
        List<LineaResumen> lineasActivas = new ArrayList<>(); // Lista solo con los artículos que tienen unidades pedidas.
        for (LineaResumen linea : pedido.lineas) { // Revisa todas las líneas del pedido.
            if (linea.cantidad > 0) { // Comprueba si la cantidad es mayor que cero.
                lineasActivas.add(linea); // Añade la línea activa a la lista final.
            } // Cierra el if.
        } // Cierra el bucle for.

        rvLineasResumen.setLayoutManager(new LinearLayoutManager(this)); // Configura el RecyclerView en orientación vertical.
        rvLineasResumen.setAdapter(new LineasResumenAdapter(lineasActivas)); // Asigna el adaptador con las líneas activas.

        tvTotalPedido.setText(formatearEuros(pedido.getTotal())); // Muestra el importe total formateado en euros.
    } // Fin de pintarResumen.

    private String formatearEuros(double importe) { // Convierte un número decimal al formato de euros europeo.
        return String.format(Locale.GERMANY, "%.2f €", importe); // Usa dos decimales, coma decimal y símbolo €.
    } // Fin de formatearEuros.

    // Adaptador para pintar cada fila de artículo
    private static class LineasResumenAdapter extends RecyclerView.Adapter<LineasResumenAdapter.LineaViewHolder> { // Adaptador interno del RecyclerView.

        private final List<LineaResumen> items; // Lista de filas que gestiona el adaptador.

        public LineasResumenAdapter(List<LineaResumen> items) { // Constructor del adaptador.
            this.items = items; // Guarda la lista de líneas a mostrar.
        } // Fin del constructor.

        static class LineaViewHolder extends RecyclerView.ViewHolder { // Guarda las vistas de una fila para reutilizarlas.
            TextView tvArticuloCantidad; // Texto del nombre del artículo y su cantidad.
            TextView tvCodigoPrecio; // Texto del código y precio unitario.
            TextView tvImporteLinea; // Texto del importe total de la fila.

            public LineaViewHolder(@NonNull View itemView) { // Recibe la vista inflada de item_linea_resumen.xml.
                super(itemView); // Pasa la vista raíz a RecyclerView.ViewHolder.
                tvArticuloCantidad = itemView.findViewById(R.id.tvArticuloCantidad); // Localiza el texto de artículo y cantidad.
                tvCodigoPrecio = itemView.findViewById(R.id.tvCodigoPrecio); // Localiza el texto de código y precio.
                tvImporteLinea = itemView.findViewById(R.id.tvImporteLinea); // Localiza el texto del importe de fila.
            } // Fin del constructor del ViewHolder.
        } // Fin de LineaViewHolder.

        @NonNull // Garantiza que no se devuelve una vista nula.
        @Override // Crea la vista de una fila cuando el RecyclerView necesita una nueva.
        public LineaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) { // Infla el XML de fila.
            View view = LayoutInflater.from(parent.getContext()) // Obtiene el inflador desde el contexto del padre.
                    .inflate(R.layout.item_linea_resumen, parent, false); // Infla item_linea_resumen sin acoplarlo aún al padre.
            return new LineaViewHolder(view); // Devuelve el ViewHolder listo para rellenarse.
        } // Fin de onCreateViewHolder.

        @Override // Rellena los datos de una fila según su posición en la lista.
        public void onBindViewHolder(@NonNull LineaViewHolder holder, int position) { // Asocia datos a las vistas.
            LineaResumen linea = items.get(position); // Obtiene el objeto de la posición actual.
            holder.tvArticuloCantidad.setText(linea.nombre + " × " + linea.cantidad); // Escribe "Nombre × Cantidad".
            holder.tvCodigoPrecio.setText( // Escribe "Cód. XXX · X,XX €/ud".
                    "Cód. " + linea.codigo + " · " + String.format(Locale.GERMANY, "%.2f", linea.precioUnitario) + " €/ud" // Formatea el precio unitario.
            ); // Cierra setText de código y precio.
            holder.tvImporteLinea.setText( // Escribe el importe total de la línea formateado en euros.
                    String.format(Locale.GERMANY, "%.2f €", linea.getImporte()) // Calcula y formatea el importe de fila.
            ); // Cierra setText del importe.
        } // Fin de onBindViewHolder.

        @Override // Indica al RecyclerView cuántas filas tiene que mostrar.
        public int getItemCount() { // Devuelve el tamaño de la lista.
            return items.size(); // Cantidad de líneas activas en el resumen.
        } // Fin de getItemCount.
    } // Fin de LineasResumenAdapter.
} // Fin de ResumenPedidoActivity.