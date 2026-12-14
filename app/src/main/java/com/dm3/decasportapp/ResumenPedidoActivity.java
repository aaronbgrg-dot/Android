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
import com.dm3.decasportapp.db.AppDatabase; // Acceso a la base de datos Room del proyecto.
import com.dm3.decasportapp.db.Producto; // Entidad que representa un producto del catálogo en Room.
import java.io.File; // Representa el fichero JSON creado en disco.
import java.io.IOException; // Excepción al escribir en el fichero.
import java.text.SimpleDateFormat; // Permite dar formato de texto a fechas.
import java.util.ArrayList; // Implementación de lista dinámica que crece según se añaden elementos.
import java.util.Date; // Representa la fecha y hora actuales.
import java.util.List; // Interfaz genérica para trabajar con colecciones ordenadas.
import java.util.Locale; // Permite formatear números y monedas según una configuración regional.
import org.json.JSONArray; // Array JSON estándar de Android.
import org.json.JSONException; // Excepción si ocurre un error al crear el JSON.
import org.json.JSONObject; // Objeto JSON estándar de Android.
import com.dm3.decasportapp.db.Delegacion; // Entidad que representa una delegación en la base de datos Room.
import com.dm3.decasportapp.db.Usuario; // Entidad que representa un usuario/comercial en la base de datos Room.

import android.widget.Toast; // Muestra mensajes emergentes breves (avisos flotantes) en pantalla.

import android.content.ActivityNotFoundException; // Error que salta si no existe ninguna app capaz de hacer lo que pedimos
import android.content.Intent;                    // "Mensaje" que se manda a Android para abrir otra pantalla o app

import android.content.ClipData;               // Permite dar permiso de lectura a la app de correo sobre el adjunto
import android.net.Uri;                        // Dirección especial (content://...) con la que se identifica el fichero adjunto
import androidx.core.content.FileProvider;     // Genera esa dirección segura para compartir un fichero privado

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

    private String emailDelegacion = ""; // Dirección de correo a la que se enviará el pedido: la de la delegación (se lee de la base de datos)

    @Override // Sobrescribe el método inicial del ciclo de vida de la Activity.
    protected void onCreate(Bundle savedInstanceState) { // Se ejecuta al abrir esta pantalla.
        super.onCreate(savedInstanceState); // Ejecuta la inicialización base de AppCompatActivity.
        setContentView(R.layout.activity_resumen_pedido); // Carga el diseño XML de la pantalla de resumen.

        PedidoEnCurso.get().restaurarSiVacio(this); // Si Android mató la app, recupera el borrador

        int idUsuario = getIntent().getIntExtra("USUARIO_ID", -1); // Lee el ID del comercial enviado desde PedidosActivity.
        int idDelegacion = getIntent().getIntExtra("DELEGACION_ID", -1); // Lee el ID de delegación enviado desde PedidosActivity.

        // Enlazar componentes del XML
        tvNumeroPedido = findViewById(R.id.tvNumeroPedido); // Conecta la variable con el TextView del número de pedido.
        tvPartner = findViewById(R.id.tvPartner); // Conecta la variable con el TextView del partner.
        tvComercial = findViewById(R.id.tvComercial); // Conecta la variable con el TextView del comercial.
        tvFecha = findViewById(R.id.tvFecha); // Conecta la variable con el TextView de la fecha.
        rvLineasResumen = findViewById(R.id.rvLineasResumen); // Conecta la variable con el RecyclerView de líneas.
        tvTotalPedido = findViewById(R.id.tvTotalPedido); // Conecta la variable con el TextView del total.
        tvEstadoConfirmacion = findViewById(R.id.tvEstadoConfirmacion); // Conecta la variable con el aviso de estado.
        tvFicheroPedidos = findViewById(R.id.tvFicheroPedidos); // Conecta la variable con el texto del fichero.
        btnVolver = findViewById(R.id.btnVolver); // Conecta la variable con el botón volver.
        btnModificar = findViewById(R.id.btnModificar); // Conecta la variable con el botón modificar.
        btnConfirmarPedido = findViewById(R.id.btnConfirmarPedido); // Conecta la variable con el botón confirmar pedido.
        btnEnviarEmail = findViewById(R.id.btnEnviarEmail); // Conecta la variable con el botón enviar por email.

        // Botones de volver y modificar -> regresan a la pantalla anterior
        btnVolver.setOnClickListener(v -> { // Volver: si el pedido ya está confirmado se da por terminado
            terminarSiConfirmado();
            finish();
        });
        btnModificar.setOnClickListener(v -> finish()); // Cierra esta pantalla al pulsar modificar.

        // Cargar artículos y cantidades reales desde PedidoEnCurso + Room
        cargarPedidoDesdeEnCurso(idUsuario, idDelegacion); // Inicia la carga de datos reales en segundo plano.
    } // Fin de onCreate.

    /** Guarda el borrador cada vez que la pantalla deja de verse (giro, segundo plano...). */
    @Override
    protected void onStop() {
        // Ejecuta el comportamiento estándar de Android al detener la pantalla
        super.onStop();
        // Guarda el estado actual del pedido en el disco del móvil para que no se pierda si el sistema cierra la app
        PedidoEnCurso.get().guardar(this);
    }

    // Construye el resumen con los productos que tengan cantidad > 0
    private void cargarPedidoDesdeEnCurso(int idUsuario, int idDelegacion) { // Lee el pedido en curso y los productos de Room.
        PedidoEnCurso pedidoEnCurso = PedidoEnCurso.get(); // Obtiene la instancia compartida del pedido en curso.
        AppDatabase db = AppDatabase.getInstance(getApplicationContext()); // Obtiene la instancia de la base de datos Room.

        new Thread(() -> { // Ejecuta la consulta a Room en un hilo secundario para no bloquear la pantalla.
            List<Producto> catalogo = db.productoDao().obtenerPorDelegacion(idDelegacion); // Consulta los productos de la delegación.
            List<LineaResumen> lineasSeleccionadas = new ArrayList<>(); // Prepara la lista de artículos con cantidad positiva.

            if (catalogo != null) { // Comprueba que la consulta haya devuelto una lista válida.
                for (Producto p : catalogo) { // Recorre cada producto del catálogo una sola vez.
                    int cantidad = pedidoEnCurso.getCantidad(p.getIdProducto()); // Obtiene la cantidad elegida para este producto.
                    if (cantidad > 0) { // Solo incluye productos con al menos 1 unidad seleccionada.
                        lineasSeleccionadas.add(new LineaResumen( // Crea una línea de resumen con los datos del producto.
                                p.getCodigo(), // Código del producto.
                                p.getNombre(), // Nombre del producto.
                                cantidad, // Cantidad seleccionada en el pedido.
                                p.getPrecioVenta() // Precio unitario en euros.
                        )); // Añade la línea a la lista.
                    } // Cierra la condición de cantidad mayor que cero.
                } // Cierra el bucle sobre el catálogo.
            } // Cierra la comprobación de catalogo no nulo.

            Usuario comercial = db.usuarioDao().obtenerPorId(idUsuario);           // Nombre real del comercial
            Delegacion delegacion = db.delegacionDao().obtenerPorId(idDelegacion); // Nombre de la delegación

            String textoComercial = (comercial != null && !comercial.nombreCompleto.isEmpty()) ? comercial.nombreCompleto : (idUsuario > 0 ? "comercial_" + idUsuario : "comercial01"); // Compone el identificador del comercial.
            String textoDelegacion = (delegacion != null && !delegacion.nombre.isEmpty()) ? delegacion.nombre : (idDelegacion > 0 ? String.valueOf(idDelegacion) : "General"); // Compone el texto de la delegación.
            emailDelegacion = (delegacion != null && delegacion.email != null) ? delegacion.email : ""; // Guarda el email de la delegación (vacío si no se encontró)
            String textoPartner = pedidoEnCurso.getIdPartner() == -1 ? getString(R.string.pedido_sin_partner) : pedidoEnCurso.getNombrePartner();
            String numero = pedidoEnCurso.isConfirmado() ? pedidoEnCurso.getNumeroPedido() : "PED-BORRADOR";

            ResumenPedidoData pedidoReal = new ResumenPedidoData( // Construye el objeto completo del resumen.
                    numero, // Identificador del pedido.
                    pedidoEnCurso.getFecha(), // Fecha de hoy.
                    textoComercial, // Comercial activo.
                    textoDelegacion, // Delegación activa.
                    textoPartner, // Partner activo.
                    lineasSeleccionadas // Lista de líneas seleccionadas.
            ); // Cierra la creación de pedidoReal.

            runOnUiThread(() -> { // Vuelve al hilo principal de interfaz para actualizar las vistas.
                pintarResumen(pedidoReal); // Pinta los datos y líneas en pantalla.
                configurarBotonesAccion(pedidoReal); // Asocia las acciones de confirmar y enviar email con este pedido.
            }); // Cierra runOnUiThread.
        }).start(); // Arranca el hilo en segundo plano.
    } // Fin de cargarPedidoDesdeEnCurso.

    // Conecta los botones Confirmar y Enviar email: primero confirmar, luego enviar
    private void configurarBotonesAccion(ResumenPedidoData pedidoActual) {
        PedidoEnCurso estado = PedidoEnCurso.get();

        if (estado.isConfirmado()) { // Pantalla recreada (giro) con el pedido ya confirmado: restaura los botones
            mostrarEstadoConfirmado(pedidoActual);
        } else {
            btnEnviarEmail.setEnabled(false); // "Enviar por email" desactivado hasta confirmar
        }

        btnConfirmarPedido.setOnClickListener(v -> {
            if (estado.getIdPartner() == -1 || pedidoActual.lineas.isEmpty()) { // Validación mínima
                Toast.makeText(this, estado.getIdPartner() == -1 ? R.string.pedido_aviso_partner : R.string.pedido_aviso_vacio, Toast.LENGTH_SHORT).show();
                return;
            }
            estado.confirmar(); // Marca confirmado y asigna el número de pedido

            estado.guardar(this); // Guarda ya el estado confirmado por si se cierra la app

            pedidoActual.numeroPedido = estado.getNumeroPedido();
            tvNumeroPedido.setText("Pedido nº " + pedidoActual.numeroPedido);
            mostrarEstadoConfirmado(pedidoActual);
        });

        btnEnviarEmail.setOnClickListener(v -> {
            if (!estado.isConfirmado()) {
                tvEstadoConfirmacion.setText("Primero debes confirmar el pedido antes de enviarlo por email.");
                tvEstadoConfirmacion.setVisibility(View.VISIBLE);
                return;
            }
            btnEnviarEmail.setEnabled(false); // Evita pulsaciones dobles mientras se guarda el archivo
            new Thread(() -> { // Escribe en disco fuera del hilo principal
                try {
                    String nombreFichero = "pedido_" + pedidoActual.numeroPedido + ".json"; // Mismo nombre = se sobrescribe
                    String contenidoJson = construirJsonPedido(pedidoActual);
                    File ficheroCreado = AccesoDatosPedidos.guardarNuevoPedidoJson(getApplicationContext(), nombreFichero, contenidoJson);
                    runOnUiThread(() -> {
                        tvFicheroPedidos.setText("📄 " + ficheroCreado.getName());
                        tvEstadoConfirmacion.setText("JSON guardado: " + ficheroCreado.getAbsolutePath());
                        btnEnviarEmail.setEnabled(true);
                        lanzarEmail(ficheroCreado, pedidoActual); // Abre el selector de correo con el JSON adjunto
                    });
                } catch (IOException | JSONException e) {
                    runOnUiThread(() -> {
                        tvEstadoConfirmacion.setText("Error al crear el JSON: " + e.getMessage());
                        tvEstadoConfirmacion.setVisibility(View.VISIBLE);
                        btnEnviarEmail.setEnabled(true);
                    });
                }
            }).start();
        });
    } // Fin de configurarBotonesAccion.

    /** Estado visual "pedido confirmado": se usa al confirmar y al recrear la pantalla tras girar. */
    private void mostrarEstadoConfirmado(ResumenPedidoData pedido) {
        tvEstadoConfirmacion.setText("Pedido " + pedido.numeroPedido + " confirmado (" + formatearEuros(pedido.getTotal()) + "). Ya puedes enviarlo por email.");
        tvEstadoConfirmacion.setVisibility(View.VISIBLE);
        tvFicheroPedidos.setText("📄 pedido_" + pedido.numeroPedido + ".json");
        btnConfirmarPedido.setEnabled(false); // No se puede confirmar dos veces
        btnModificar.setEnabled(false);       // Ya confirmado: no se modifica
        btnEnviarEmail.setEnabled(true);
    }

    /**
     * Abre el selector de apps de correo (Gmail, Outlook...) con destinatario, asunto y cuerpo rellenos
     * y el JSON del pedido ya adjunto. El usuario elige la app y pulsa Enviar.
     */
    private void lanzarEmail(File fichero, ResumenPedidoData pedido) {                        // Método que prepara y abre el correo con el fichero adjunto
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", fichero); // Crea la dirección segura (content://) del fichero JSON para compartirlo

        int unidades = 0;                                                                     // Contador de unidades totales (se usa en el cuerpo del correo)
        for (LineaResumen l : pedido.lineas) unidades += l.cantidad;                          // Suma las unidades de cada línea del pedido

        String asunto = getString(R.string.email_asunto, pedido.numeroPedido, pedido.partner, pedido.fecha); // Construye el asunto rellenando los huecos del texto
        String cuerpo = getString(R.string.email_cuerpo, pedido.numeroPedido, pedido.fecha, pedido.partner, // Construye el cuerpo rellenando los huecos del texto
                pedido.comercial, pedido.lineas.size(), unidades, formatearEuros(pedido.getTotal()));        // (comercial, nº de artículos, unidades y total)

        Intent envio = new Intent(Intent.ACTION_SEND);                                        // Crea el "mensaje" de Android que significa "quiero enviar algo"
        envio.setType("message/rfc822");                                                      // Indica que es un correo: así solo salen apps de email en el selector
        envio.putExtra(Intent.EXTRA_EMAIL, new String[]{emailDelegacion});                    // Pone el destinatario: la delegación
        envio.putExtra(Intent.EXTRA_SUBJECT, asunto);                                         // Pone el asunto
        envio.putExtra(Intent.EXTRA_TEXT, cuerpo);                                            // Pone el cuerpo del mensaje
        envio.putExtra(Intent.EXTRA_STREAM, uri);                                             // Adjunta el fichero JSON
        envio.setClipData(ClipData.newRawUri("pedido", uri));                            // Hace que el permiso de lectura llegue a la app de correo que se elija
        envio.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);                                // Da permiso temporal a la app de correo para LEER el fichero (solo leer)

        try {                                                                                 // Intenta abrir el selector de apps
            startActivity(Intent.createChooser(envio, getString(R.string.email_selector)));   // Muestra la ventana para elegir Gmail, Outlook, etc.
        } catch (ActivityNotFoundException e) {                                               // Si el móvil no tiene ninguna app de correo...
            Toast.makeText(this, R.string.email_sin_app, Toast.LENGTH_LONG).show();    // ...avisa al usuario con un mensaje
        }                                                                                     // Fin del try/catch
    }                                                                                         // Fin del método lanzarEmail                                                                                        // Fin del método lanzarEmail

    /** Si el pedido ya estaba confirmado, lo da por terminado y vacía el pedido en curso. */
    private void terminarSiConfirmado() {
        if (PedidoEnCurso.get().isConfirmado()) {
            PedidoEnCurso.get().vaciar();
            PedidoEnCurso.get().borrarGuardado(this);
        }
    }

    private void pintarResumen(ResumenPedidoData pedido) { // Rellena todos los campos visuales con el pedido recibido.
        tvNumeroPedido.setText("Pedido nº " + pedido.numeroPedido); // Muestra el número de pedido.
        tvPartner.setText("Partner: " + pedido.partner); // Muestra el partner.
        tvComercial.setText("Comercial: " + pedido.comercial + " · Delegación: " + pedido.delegacion); // Muestra comercial y delegación.
        tvFecha.setText("Fecha del pedido: " + pedido.fecha); // Muestra la fecha.
        tvFicheroPedidos.setText("📄 pedido_" + pedido.numeroPedido + ".json"); // Muestra el nombre del fichero JSON asociado.

        // Filtrar solo los artículos con cantidad > 0
        List<LineaResumen> lineasActivas = new ArrayList<>(); // Crea una lista limpia con líneas válidas.
        for (LineaResumen linea : pedido.lineas) { // Recorre las líneas del pedido.
            if (linea.cantidad > 0) { // Comprueba que la cantidad sea mayor que cero.
                lineasActivas.add(linea); // Añade la línea activa.
            } // Cierra el if.
        } // Cierra el bucle for.

        rvLineasResumen.setLayoutManager(new LinearLayoutManager(this)); // Configura el RecyclerView en lista vertical.
        rvLineasResumen.setAdapter(new LineasResumenAdapter(lineasActivas)); // Asigna el adaptador con las líneas activas.

        tvTotalPedido.setText(formatearEuros(pedido.getTotal())); // Muestra el importe total formateado en euros.
    } // Fin de pintarResumen.

    // Construye el texto JSON con los datos del pedido actual
    private String construirJsonPedido(ResumenPedidoData pedido) throws JSONException { // Convierte ResumenPedidoData a JSON.
        JSONObject raiz = new JSONObject(); // Objeto principal del JSON.
        raiz.put("numeroPedido", pedido.numeroPedido); // Número de pedido.
        raiz.put("fecha", pedido.fecha); // Fecha del pedido.
        raiz.put("comercial", pedido.comercial); // Comercial activo.
        raiz.put("delegacion", pedido.delegacion); // Delegación del pedido.
        raiz.put("partner", pedido.partner); // Partner del pedido.
        raiz.put("total", pedido.getTotal()); // Total calculado.

        JSONArray lineasJson = new JSONArray(); // Lista JSON de artículos con cantidad > 0.
        if (pedido.lineas != null) { // Comprueba que haya lista de líneas.
            for (LineaResumen linea : pedido.lineas) { // Recorre cada línea del pedido.
                if (linea.cantidad > 0) { // Solo incluye artículos pedidos.
                    JSONObject item = new JSONObject(); // Objeto JSON de la línea.
                    item.put("codigo", linea.codigo); // Código del artículo.
                    item.put("nombre", linea.nombre); // Nombre del artículo.
                    item.put("cantidad", linea.cantidad); // Unidades pedidas.
                    item.put("precioUnitario", linea.precioUnitario); // Precio unitario.
                    item.put("importe", linea.getImporte()); // Importe de la línea.
                    lineasJson.put(item); // Añade la línea al array.
                } // Cierra el if de cantidad mayor que cero.
            } // Cierra el bucle for de líneas.
        } // Cierra el if de pedido.lineas no nulo.
        raiz.put("lineas", lineasJson); // Inserta las líneas en el objeto raíz.
        return raiz.toString(2); // Devuelve el JSON formateado con sangría.
    } // Fin de construirJsonPedido.

    private String formatearEuros(double importe) { // Formatea un importe decimal en euros con dos decimales.
        return String.format(Locale.GERMANY, "%.2f €", importe); // Aplica formato europeo (coma decimal y símbolo €).
    } // Fin de formatearEuros.

    // Adaptador para pintar cada fila de artículo
    private static class LineasResumenAdapter extends RecyclerView.Adapter<LineasResumenAdapter.LineaViewHolder> { // Adaptador de la lista.

        private final List<LineaResumen> items; // Lista de líneas mostradas en el RecyclerView.

        public LineasResumenAdapter(List<LineaResumen> items) { // Constructor del adaptador.
            this.items = items; // Guarda la lista de líneas.
        } // Fin del constructor.

        static class LineaViewHolder extends RecyclerView.ViewHolder { // Guarda las referencias de las vistas de cada fila.
            TextView tvArticuloCantidad; // Muestra nombre y cantidad del artículo.
            TextView tvCodigoPrecio; // Muestra código y precio unitario.
            TextView tvImporteLinea; // Muestra el importe total de esa fila.

            public LineaViewHolder(@NonNull View itemView) { // Constructor del ViewHolder.
                super(itemView); // Pasa la vista de la fila a RecyclerView.ViewHolder.
                tvArticuloCantidad = itemView.findViewById(R.id.tvArticuloCantidad); // Enlaza el texto de artículo y cantidad.
                tvCodigoPrecio = itemView.findViewById(R.id.tvCodigoPrecio); // Enlaza el texto de código y precio.
                tvImporteLinea = itemView.findViewById(R.id.tvImporteLinea); // Enlaza el texto del importe de fila.
            } // Fin del constructor de LineaViewHolder.
        } // Fin de LineaViewHolder.

        @NonNull // Indica que siempre devuelve un ViewHolder válido.
        @Override // Crea la vista de una fila nueva cuando hace falta.
        public LineaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) { // Infla el XML de cada fila.
            View view = LayoutInflater.from(parent.getContext()) // Obtiene el LayoutInflater desde el contexto del padre.
                    .inflate(R.layout.item_linea_resumen, parent, false); // Infla item_linea_resumen.xml.
            return new LineaViewHolder(view); // Devuelve el ViewHolder creado.
        } // Fin de onCreateViewHolder.

        @Override // Rellena los datos de una fila según su posición.
        public void onBindViewHolder(@NonNull LineaViewHolder holder, int position) { // Asigna valores a las vistas de la fila.
            LineaResumen linea = items.get(position); // Obtiene la línea correspondiente a la posición.
            holder.tvArticuloCantidad.setText(linea.nombre + " × " + linea.cantidad); // Pinta "Nombre × Cantidad".
            holder.tvCodigoPrecio.setText( // Pinta código y precio unitario formateado.
                    "Cód. " + linea.codigo + " · " + String.format(Locale.GERMANY, "%.2f", linea.precioUnitario) + " €/ud" // Texto con código y precio.
            ); // Cierra setText de código y precio.
            holder.tvImporteLinea.setText( // Pinta el importe total de la línea.
                    String.format(Locale.GERMANY, "%.2f €", linea.getImporte()) // Calcula y formatea el importe de la fila.
            ); // Cierra setText del importe.
        } // Fin de onBindViewHolder.

        @Override // Devuelve el número total de filas a mostrar.
        public int getItemCount() { // Indica cuántos elementos hay en el adaptador.
            return items.size(); // Devuelve el tamaño de la lista de líneas.
        } // Fin de getItemCount.
    } // Fin de LineasResumenAdapter.
} // Fin de ResumenPedidoActivity.