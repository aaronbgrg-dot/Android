package com.dm3.decasportapp; // Paquete principal de la aplicación

import android.os.Bundle; // Guarda y restaura el estado de la Activity
import android.text.Editable; // Texto editable del campo de búsqueda
import android.text.TextWatcher; // Escucha cambios en tiempo real mientras se escribe
import android.view.View; // Clase base de vistas en Android
import android.widget.AdapterView; // Gestiona eventos de selección en Spinner/AdapterView
import android.widget.ArrayAdapter; // Adaptador simple para la lista del Spinner de localidades
import android.widget.EditText; // Campo de texto editable
import android.widget.Spinner; // Lista desplegable para seleccionar localidad
import android.widget.Toast; // Mensajes emergentes breves en pantalla

import androidx.appcompat.app.AppCompatActivity; // Clase base para Activities con ActionBar/compatibilidad
import androidx.recyclerview.widget.LinearLayoutManager; // Dispone los elementos del RecyclerView en lista vertical
import androidx.recyclerview.widget.RecyclerView; // Lista reciclable para mostrar clientes/partners

import com.dm3.decasportapp.db.AppDatabase; // Base de datos Room de la aplicación
import com.dm3.decasportapp.db.Cliente; // Entidad Cliente de Room
import com.dm3.decasportapp.db.ClienteDao; // Interfaz DAO con consultas/operaciones sobre Cliente
import com.google.android.material.appbar.MaterialToolbar; // Barra superior de Material Design
import com.google.android.material.button.MaterialButton; // Botón de Material Design

import java.util.ArrayList; // Lista dinámica en memoria
import java.util.List; // Interfaz genérica de listas
import java.util.concurrent.ExecutorService; // Ejecutor para tareas en hilo secundario
import java.util.concurrent.Executors; // Fábrica de ejecutores de hilos

// Actividad principal para consultar, filtrar y dar de alta clientes/partners
public class ClientesPartnersActivity extends AppCompatActivity {

    // Opción por defecto del Spinner para mostrar todas las localidades sin filtrar
    private static final String TODAS_LAS_LOCALIDADES = "Todas";

    // Hilo único en segundo plano para no bloquear la UI al leer/escribir en Room
    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
    // Lista completa en memoria para filtrar rápido por nombre, localidad o ambos
    private final List<Cliente> todosLosClientes = new ArrayList<>();
    // Lista de valores disponibles en el Spinner de localidades
    private final List<String> localidadesDisponibles = new ArrayList<>();

    private ClienteDao clienteDao; // Acceso a la base de datos de clientes
    private ClienteItemView clienteItemView; // Adaptador/vista de fila renombrado a ClienteItemView
    private ArrayAdapter<String> localidadAdapter; // Adaptador para poblar el Spinner

    private EditText etBuscarCliente; // Campo de búsqueda por nombre
    private Spinner spLocalidadBuscar; // Desplegable de filtro por localidad
    private EditText etNombreCliente; // Campo de alta: nombre del cliente/partner
    private EditText etDireccionCliente; // Campo de alta: dirección
    private EditText etTelefonoCliente; // Campo de alta: teléfono
    private EditText etEmailCliente; // Campo de alta: correo electrónico
    private MaterialButton btnDarDeAlta; // Botón para guardar el nuevo cliente/partner

    @Override // Sobrescribe el ciclo de vida inicial de la Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); // Ejecuta la inicialización de AppCompatActivity
        setContentView(R.layout.activity_clientes_partners); // Asocia el layout XML de esta pantalla

        // Obtiene el DAO desde la instancia singleton de la base de datos Room
        clienteDao = AppDatabase.getInstance(getApplicationContext()).clienteDao();

        // Vincula la toolbar superior y configura el botón atrás para cerrar la pantalla
        MaterialToolbar toolbar = findViewById(R.id.toolbarClientesPartners);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Vincula cada vista del XML con su variable Java
        etBuscarCliente = findViewById(R.id.etBuscarCliente);
        spLocalidadBuscar = findViewById(R.id.spLocalidadBuscar);
        etNombreCliente = findViewById(R.id.etNombreCliente);
        etDireccionCliente = findViewById(R.id.etDireccionCliente);
        etTelefonoCliente = findViewById(R.id.etTelefonoCliente);
        etEmailCliente = findViewById(R.id.etEmailCliente);
        btnDarDeAlta = findViewById(R.id.btnDarDeAlta);

        configurarSpinnerLocalidades(); // Prepara el desplegable de localidades
        configurarRecyclerView(); // Prepara la lista y las acciones de editar/eliminar
        configurarListeners(); // Conecta búsqueda, filtro y botón de alta

        // Carga los registros existentes desde Room al abrir la pantalla
        cargarClientes();
    }

    // Configura el Spinner con la opción inicial "Todas"
    private void configurarSpinnerLocalidades() {
        localidadesDisponibles.add(TODAS_LAS_LOCALIDADES); // Añade la opción por defecto
        localidadAdapter = new ArrayAdapter<>( // Crea el adaptador con el diseño estándar de Spinner
                this,
                android.R.layout.simple_spinner_item,
                localidadesDisponibles
        );
        // Define el diseño de cada fila cuando se despliega el Spinner
        localidadAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLocalidadBuscar.setAdapter(localidadAdapter); // Asigna el adaptador al Spinner
    }

    // Configura el RecyclerView y el listener de cada fila usando ClienteItemView
    private void configurarRecyclerView() {
        RecyclerView rvClientes = findViewById(R.id.rvClientesPartners); // Busca el RecyclerView en el XML
        rvClientes.setLayoutManager(new LinearLayoutManager(this)); // Lista vertical estándar

        // Crea la instancia de ClienteItemView implementando su interfaz de eventos
        clienteItemView = new ClienteItemView(new ClienteItemView.OnClienteActionListener() {
            @Override // Se ejecuta al pulsar el icono de editar en una fila
            public void onEditar(Cliente cliente) {
                etNombreCliente.setText(cliente.getNombre()); // Carga el nombre en el formulario
                etDireccionCliente.setText(cliente.getDireccion()); // Carga la dirección en el formulario
                // getTelefono() devuelve int, así que se convierte a String para setText(...)
                String telTexto = cliente.getTelefono() > 0 ? String.valueOf(cliente.getTelefono()) : "";
                etTelefonoCliente.setText(telTexto); // Carga el teléfono en su campo
                etEmailCliente.setText(cliente.getEmail()); // Carga el email en su campo
                Toast.makeText(ClientesPartnersActivity.this, // Avisa al usuario del registro cargado
                        "Editando: " + cliente.getNombre(), Toast.LENGTH_SHORT).show();
            }

            @Override // Se ejecuta al pulsar el icono de eliminar en una fila
            public void onEliminar(Cliente cliente) {
                eliminarCliente(cliente); // Lanza el borrado del cliente seleccionado
            }
        });
        rvClientes.setAdapter(clienteItemView); // Conecta ClienteItemView al RecyclerView
    }

    // Registra los listeners de texto, selección de localidad y botón de alta
    private void configurarListeners() {
        // Filtra cada vez que el usuario escribe o borra caracteres en el buscador
        etBuscarCliente.addTextChangedListener(new TextWatcher() {
            @Override // Antes de cambiar el texto (no se necesita acción aquí)
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override // Mientras cambia el texto, reaplica los filtros combinados
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                aplicarFiltros();
            }

            @Override // Después de cambiar el texto (no se necesita acción aquí)
            public void afterTextChanged(Editable s) { }
        });

        // Filtra cada vez que se elige otra localidad en el Spinner
        spLocalidadBuscar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override // Al seleccionar un elemento del Spinner
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                aplicarFiltros();
            }

            @Override // Si no hay selección (no se necesita acción aquí)
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        // Al pulsar "Dar de alta", valida y guarda un nuevo cliente en segundo plano
        btnDarDeAlta.setOnClickListener(v -> guardarNuevoCliente());
    }

    // Lee todos los clientes desde Room en un hilo secundario
    private void cargarClientes() {
        dbExecutor.execute(() -> {
            // Comprueba que "obtenerTodos()" exista con ese nombre exacto en tu ClienteDao
            List<Cliente> clientesBD = clienteDao.obtenerTodos();
            runOnUiThread(() -> { // Vuelve al hilo principal para actualizar la UI
                todosLosClientes.clear(); // Limpia la lista en memoria
                if (clientesBD != null) { // Si la consulta devolvió datos
                    todosLosClientes.addAll(clientesBD); // Guarda la copia actualizada
                }
                actualizarSpinnerLocalidades(); // Refresca las localidades disponibles
                aplicarFiltros(); // Aplica búsqueda y localidad sobre la nueva lista
            });
        });
    }

    // Rellena el Spinner con localidades únicas sin repetir mayúsculas/minúsculas
    private void actualizarSpinnerLocalidades() {
        String seleccionAnterior = (String) spLocalidadBuscar.getSelectedItem(); // Guarda elección actual

        localidadesDisponibles.clear(); // Vacía opciones anteriores
        localidadesDisponibles.add(TODAS_LAS_LOCALIDADES); // Mantiene "Todas" como primera opción

        for (Cliente c : todosLosClientes) { // Recorre todos los clientes cargados
            // Comprueba que getLocalidad() exista con ese nombre en tu clase Cliente
            String loc = c.getLocalidad();
            if (loc != null) { // Evita NullPointerException si es null
                String limpia = loc.trim(); // Quita espacios en blanco sobrantes
                // Añade la localidad solo si no está vacía ni repetida
                if (!limpia.isEmpty() && !contieneIgnorandoMayusculas(localidadesDisponibles, limpia)) {
                    localidadesDisponibles.add(limpia);
                }
            }
        }

        localidadAdapter.notifyDataSetChanged(); // Avisa al Spinner de que cambió su lista

        // Si había una localidad seleccionada antes, intenta volver a seleccionarla
        if (seleccionAnterior != null) {
            int idx = buscarIndiceIgnorandoMayusculas(localidadesDisponibles, seleccionAnterior);
            if (idx >= 0) { // Si sigue existiendo en la lista
                spLocalidadBuscar.setSelection(idx);
            }
        }
    }

    // Filtra todosLosClientes por texto de nombre y localidad seleccionada
    private void aplicarFiltros() {
        String textoNombre = etBuscarCliente.getText().toString().trim().toLowerCase(); // Texto buscado
        String localidadSeleccionada = (String) spLocalidadBuscar.getSelectedItem(); // Localidad elegida

        // Activa filtro de localidad solo si se eligió algo distinto de "Todas"
        boolean filtrarPorLocalidad = localidadSeleccionada != null
                && !TODAS_LAS_LOCALIDADES.equalsIgnoreCase(localidadSeleccionada);
        String locFiltro = filtrarPorLocalidad ? localidadSeleccionada.trim().toLowerCase() : "";

        List<Cliente> resultado = new ArrayList<>(); // Lista filtrada que se mostrará en pantalla
        for (Cliente c : todosLosClientes) { // Evalúa cada cliente
            String nombre = c.getNombre() != null ? c.getNombre().toLowerCase() : "";
            String localidad = c.getLocalidad() != null ? c.getLocalidad().toLowerCase() : "";

            boolean coincideNombre = textoNombre.isEmpty() || nombre.contains(textoNombre);
            boolean coincideLocalidad = !filtrarPorLocalidad || localidad.equals(locFiltro);

            if (coincideNombre && coincideLocalidad) { // Si cumple ambos criterios
                resultado.add(c); // Lo incluye en el resultado
            }
        }

        clienteItemView.setClientes(resultado); // Envía la lista filtrada a ClienteItemView
    }

    // Valida el formulario e inserta un nuevo Cliente en Room
    private void guardarNuevoCliente() {
        String nombre = etNombreCliente.getText().toString().trim(); // Lee nombre sin espacios extremos
        String direccion = etDireccionCliente.getText().toString().trim(); // Lee dirección
        String telefonoTexto = etTelefonoCliente.getText().toString().trim(); // Lee teléfono como texto
        String email = etEmailCliente.getText().toString().trim(); // Lee email

        if (nombre.isEmpty()) { // El nombre es obligatorio para dar de alta
            etNombreCliente.setError("Introduce un nombre"); // Muestra error en el campo
            etNombreCliente.requestFocus(); // Enfoca el campo nombre
            return; // Cancela el guardado
        }

        int telefonoNumero = 0; // Valor por defecto si el campo de teléfono está vacío
        if (!telefonoTexto.isEmpty()) { // Si el usuario escribió un teléfono
            try {
                telefonoNumero = Integer.parseInt(telefonoTexto); // Convierte el texto a int
            } catch (NumberFormatException e) { // Si no es un número entero válido
                etTelefonoCliente.setError("Teléfono no válido"); // Marca error en el campo
                etTelefonoCliente.requestFocus(); // Enfoca el campo teléfono
                return; // Cancela el guardado
            }
        }

        final int telFinal = telefonoNumero; // Copia final para usar dentro del hilo secundario

        dbExecutor.execute(() -> { // Ejecuta inserción fuera del hilo principal
            Cliente nuevo = new Cliente(); // Crea una nueva instancia de Cliente
            nuevo.setNombre(nombre); // Asigna nombre (ajusta setter si tu clase usa otro nombre)
            nuevo.setDireccion(direccion); // Asigna dirección
            nuevo.setTelefono(telFinal); // Asigna teléfono como int
            nuevo.setEmail(email); // Asigna email

            // Comprueba que "insertar(nuevo)" exista con ese nombre exacto en tu ClienteDao
            clienteDao.insertar(nuevo);

            runOnUiThread(() -> { // Vuelve al hilo principal para limpiar y recargar
                limpiarFormulario(); // Vacía los campos tras guardar
                Toast.makeText(this, "Cliente/partner dado de alta", Toast.LENGTH_SHORT).show();
                cargarClientes(); // Actualiza la lista desde Room
            });
        });
    }

    // Elimina un Cliente existente en Room en segundo plano
    private void eliminarCliente(Cliente cliente) {
        dbExecutor.execute(() -> { // Ejecuta borrado fuera del hilo principal
            // Comprueba que "eliminar(cliente)" exista con ese nombre exacto en tu ClienteDao
            clienteDao.eliminar(cliente);
            runOnUiThread(() -> { // Vuelve al hilo principal para avisar y refrescar
                Toast.makeText(this, "Eliminado correctamente", Toast.LENGTH_SHORT).show();
                cargarClientes(); // Recarga los clientes restantes
            });
        });
    }

    // Limpia todos los campos del formulario de alta
    private void limpiarFormulario() {
        etNombreCliente.setText(""); // Borra nombre
        etDireccionCliente.setText(""); // Borra dirección
        etTelefonoCliente.setText(""); // Borra teléfono
        etEmailCliente.setText(""); // Borra email
    }

    // Comprueba si una lista contiene un texto ignorando mayúsculas/minúsculas
    private boolean contieneIgnorandoMayusculas(List<String> lista, String valor) {
        return buscarIndiceIgnorandoMayusculas(lista, valor) >= 0;
    }

    // Devuelve el índice de un texto en una lista ignorando mayúsculas/minúsculas (o -1 si no está)
    private int buscarIndiceIgnorandoMayusculas(List<String> lista, String valor) {
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).equalsIgnoreCase(valor)) {
                return i;
            }
        }
        return -1;
    }

    @Override // Se ejecuta al destruir definitivamente la Activity
    protected void onDestroy() {
        super.onDestroy(); // Llama a la implementación de la superclase
        dbExecutor.shutdown(); // Cierra el hilo de base de datos para evitar fugas
    }
}