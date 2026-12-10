package com.dm3.decasportapp; // Paquete principal de la aplicación.

import android.content.Intent; // Permite leer los datos extras enviados desde MainActivity.
import android.os.Bundle; // Guarda y restaura el estado de la Activity.
import android.text.Editable; // Texto editable del campo de búsqueda.
import android.text.TextWatcher; // Escucha cambios en tiempo real mientras se escribe.
import android.view.View; // Clase base de vistas en Android.
import android.widget.AdapterView; // Gestiona eventos de selección en Spinner/AdapterView.
import android.widget.ArrayAdapter; // Adaptador simple para la lista del Spinner de localidades.
import android.widget.EditText; // Campo de texto editable.
import android.widget.Spinner; // Lista desplegable para seleccionar localidad.
import android.widget.Toast; // Mensajes emergentes breves en pantalla.

import androidx.appcompat.app.AppCompatActivity; // Clase base para Activities con ActionBar/compatibilidad.
import androidx.recyclerview.widget.LinearLayoutManager; // Dispone los elementos del RecyclerView en lista vertical.
import androidx.recyclerview.widget.RecyclerView; // Lista reciclable para mostrar clientes/partners.

import com.dm3.decasportapp.db.AppDatabase; // Base de datos Room de la aplicación.
import com.dm3.decasportapp.db.Cliente; // Entidad Cliente de Room.
import com.dm3.decasportapp.db.ClienteDao; // Interfaz DAO con consultas/operaciones sobre Cliente.
import com.google.android.material.appbar.MaterialToolbar; // Barra superior de Material Design.
import com.google.android.material.button.MaterialButton; // Botón de Material Design.

import java.util.ArrayList; // Lista dinámica en memoria.
import java.util.List; // Interfaz genérica de listas.
import java.util.concurrent.ExecutorService; // Ejecutor para tareas en hilo secundario.
import java.util.concurrent.Executors; // Fábrica de ejecutores de hilos.

// Actividad principal para consultar, filtrar y dar de alta clientes/partners.
public class ClientesPartnersActivity extends AppCompatActivity { // Declara la clase pública ClientesPartnersActivity.

    // Hilo único en segundo plano para no bloquear la UI al leer/escribir en Room.
    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor(); // Ejecutor de base de datos.
    // Lista completa en memoria para filtrar rápido por nombre, localidad o ambos.
    private final List<Cliente> todosLosClientes = new ArrayList<>(); // Almacena todos los clientes cargados.
    // Lista de valores disponibles en el Spinner de localidades.
    private final List<String> localidadesDisponibles = new ArrayList<>(); // Almacena las opciones del Spinner.

    private ClienteDao clienteDao; // Acceso a la base de datos de clientes.
    private ClienteItemView clienteItemView; // Adaptador/vista de fila renombrado a ClienteItemView.
    private ArrayAdapter<String> localidadAdapter; // Adaptador para poblar el Spinner.

    private EditText etBuscarCliente; // Campo de búsqueda por nombre.
    private Spinner spLocalidadBuscar; // Desplegable de filtro por localidad.
    private EditText etNombreCliente; // Campo de alta: nombre del cliente/partner.
    private EditText etDireccionCliente; // Campo de alta: dirección.
    private EditText etLocalidad; // Campo de alta: localidad del cliente/partner.
    private EditText etTelefonoCliente; // Campo de alta: teléfono.
    private EditText etEmailCliente; // Campo de alta: correo electrónico.
    private MaterialButton btnDarDeAlta; // Botón para guardar el nuevo cliente/partner.

    private int idUsuarioSesion = -1; // Guarda el ID del usuario recibido por Intent desde MainActivity.
    private int idDelegacionSesion = -1; // Guarda el ID de delegación recibido por Intent desde MainActivity.

    @Override // Sobrescribe el ciclo de vida inicial de la Activity.
    protected void onCreate(Bundle savedInstanceState) { // Método inicial al crear la pantalla.
        super.onCreate(savedInstanceState); // Ejecuta la inicialización de AppCompatActivity.
        setContentView(R.layout.activity_clientes_partners); // Asocia el layout XML de esta pantalla.

        Intent intent = getIntent(); // Recupera el Intent que abrió ClientesPartnersActivity.
        if (intent != null) { // Comprueba que exista un Intent antes de leer sus extras.
            idUsuarioSesion = intent.getIntExtra("USUARIO_ID", -1); // Lee USUARIO_ID (-1 si no llegó).
            idDelegacionSesion = intent.getIntExtra("DELEGACION_ID", -1); // Lee DELEGACION_ID (-1 si no llegó).
        } // Cierra la comprobación del Intent.

        // Obtiene el DAO desde la instancia singleton de la base de datos Room.
        clienteDao = AppDatabase.getInstance(getApplicationContext()).clienteDao(); // Inicializa clienteDao.

        // Vincula la toolbar superior y configura el botón atrás para cerrar la pantalla.
        MaterialToolbar toolbar = findViewById(R.id.toolbarClientesPartners); // Busca la toolbar en el XML.
        toolbar.setNavigationOnClickListener(v -> finish()); // Cierra esta Activity al pulsar atrás.

        // Vincula cada vista del XML con su variable Java.
        etBuscarCliente = findViewById(R.id.etBuscarCliente); // Enlaza el buscador por nombre.
        spLocalidadBuscar = findViewById(R.id.spLocalidadBuscar); // Enlaza el Spinner de localidades.
        etNombreCliente = findViewById(R.id.etNombreCliente); // Enlaza el campo de nombre.
        etDireccionCliente = findViewById(R.id.etDireccionCliente); // Enlaza el campo de dirección.
        etLocalidad = findViewById(R.id.etLocalidad); // Enlaza el campo de localidad del XML.
        etTelefonoCliente = findViewById(R.id.etTelefonoCliente); // Enlaza el campo de teléfono.
        etEmailCliente = findViewById(R.id.etEmailCliente); // Enlaza el campo de email.
        btnDarDeAlta = findViewById(R.id.btnDarDeAlta); // Enlaza el botón de dar de alta.

        configurarSpinnerLocalidades(); // Prepara el desplegable de localidades.
        configurarRecyclerView(); // Prepara la lista y las acciones de editar/eliminar.
        configurarListeners(); // Conecta búsqueda, filtro y botón de alta.

        // Carga los registros existentes desde Room al abrir la pantalla.
        cargarClientes(); // Dispara la lectura inicial de clientes.
    } // Fin de onCreate.

    // Configura el Spinner con la opción inicial traducida ("Todas" / "Guztiak" / "All").
    private void configurarSpinnerLocalidades() { // Inicializa el adaptador de localidades.
        // CAMBIO 1: opción inicial del Spinner desde strings_clientes.xml.
        localidadesDisponibles.add(getString(R.string.todas_las_localidades));
        localidadAdapter = new ArrayAdapter<>( // Crea el adaptador con el diseño estándar de Spinner.
                this, // Contexto de la Activity actual.
                android.R.layout.simple_spinner_item, // Layout para el elemento seleccionado.
                localidadesDisponibles // Lista de localidades a mostrar.
        ); // Cierra el constructor de ArrayAdapter.
        // Define el diseño de cada fila cuando se despliega el Spinner.
        localidadAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item); // Layout desplegable.
        spLocalidadBuscar.setAdapter(localidadAdapter); // Asigna el adaptador al Spinner.
    } // Fin de configurarSpinnerLocalidades.

    // Configura el RecyclerView y el listener de cada fila usando ClienteItemView.
    private void configurarRecyclerView() { // Prepara la lista de clientes en pantalla.
        RecyclerView rvClientes = findViewById(R.id.rvClientesPartners); // Busca el RecyclerView en el XML.
        rvClientes.setLayoutManager(new LinearLayoutManager(this)); // Lista vertical estándar.

        // Crea la instancia de ClienteItemView implementando su interfaz de eventos.
        clienteItemView = new ClienteItemView(new ClienteItemView.OnClienteActionListener() { // Crea el listener de fila.
            @Override // Se ejecuta al pulsar el icono de editar en una fila.
            public void onEditar(Cliente cliente) { // Recibe el cliente seleccionado para editar.
                etNombreCliente.setText(cliente.getNombre()); // Carga el nombre en el formulario.
                etDireccionCliente.setText(cliente.getDireccion()); // Carga la dirección en el formulario.
                etLocalidad.setText(cliente.getLocalidad() != null ? cliente.getLocalidad() : ""); // Carga localidad.
                // getTelefono() devuelve int, así que se convierte a String para setText(...).
                String telTexto = cliente.getTelefono() > 0 ? String.valueOf(cliente.getTelefono()) : ""; // Formatea teléfono.
                etTelefonoCliente.setText(telTexto); // Carga el teléfono en su campo.
                etEmailCliente.setText(cliente.getEmail()); // Carga el email en su campo.
                Toast.makeText(ClientesPartnersActivity.this, // Avisa al usuario del registro cargado.
                        "Editando: " + cliente.getNombre(), Toast.LENGTH_SHORT).show(); // Muestra el Toast.
            } // Fin de onEditar.

            @Override // Se ejecuta al pulsar el icono de eliminar en una fila.
            public void onEliminar(Cliente cliente) { // Recibe el cliente seleccionado para eliminar.
                eliminarCliente(cliente); // Lanza el borrado del cliente seleccionado.
            } // Fin de onEliminar.
        }); // Cierra la creación de ClienteItemView.
        rvClientes.setAdapter(clienteItemView); // Conecta ClienteItemView al RecyclerView.
    } // Fin de configurarRecyclerView.

    // Registra los listeners de texto, selección de localidad y botón de alta.
    private void configurarListeners() { // Conecta los eventos de la interfaz.
        // Filtra cada vez que el usuario escribe o borra caracteres en el buscador.
        etBuscarCliente.addTextChangedListener(new TextWatcher() { // Añade escuchador al EditText de búsqueda.
            @Override // Antes de cambiar el texto (no se necesita acción aquí).
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { } // Sin acción previa.

            @Override // Mientras cambia el texto, reaplica los filtros combinados.
            public void onTextChanged(CharSequence s, int start, int before, int count) { // Al cambiar el texto.
                aplicarFiltros(); // Refresca la lista filtrada.
            } // Fin de onTextChanged.

            @Override // Después de cambiar el texto (no se necesita acción aquí).
            public void afterTextChanged(Editable s) { } // Sin acción posterior.
        }); // Cierra el TextWatcher.

        // Filtra cada vez que se elige otra localidad en el Spinner.
        spLocalidadBuscar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // Listener del Spinner.
            @Override // Al seleccionar un elemento del Spinner.
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { // Al elegir opción.
                aplicarFiltros(); // Refresca la lista filtrada por localidad y nombre.
            } // Fin de onItemSelected.

            @Override // Si no hay selección (no se necesita acción aquí).
            public void onNothingSelected(AdapterView<?> parent) { } // Sin acción si no hay selección.
        }); // Cierra el OnItemSelectedListener.

        // Al pulsar "Dar de alta", valida y guarda un nuevo cliente en segundo plano.
        btnDarDeAlta.setOnClickListener(v -> guardarNuevoCliente()); // Llama a guardarNuevoCliente al pulsar.
    } // Fin de configurarListeners.

    // Lee todos los clientes desde Room en un hilo secundario.
    private void cargarClientes() { // Consulta todos los registros de la tabla clientes.
        dbExecutor.execute(() -> { // Ejecuta la consulta en el hilo de base de datos.
            // Comprueba que "obtenerTodos()" exista con ese nombre exacto en tu ClienteDao.
            List<Cliente> clientesBD = clienteDao.obtenerTodos(); // Obtiene los clientes desde Room.
            runOnUiThread(() -> { // Vuelve al hilo principal para actualizar la UI.
                todosLosClientes.clear(); // Limpia la lista en memoria.
                if (clientesBD != null) { // Si la consulta devolvió datos.
                    todosLosClientes.addAll(clientesBD); // Guarda la copia actualizada.
                } // Cierra el if de clientesBD.
                actualizarSpinnerLocalidades(); // Refresca las localidades disponibles.
                aplicarFiltros(); // Aplica búsqueda y localidad sobre la nueva lista.
            }); // Cierra runOnUiThread.
        }); // Cierra dbExecutor.execute.
    } // Fin de cargarClientes.

    // Rellena el Spinner con localidades únicas sin repetir mayúsculas/minúsculas.
    private void actualizarSpinnerLocalidades() { // Reconstruye la lista de opciones del Spinner.
        String seleccionAnterior = (String) spLocalidadBuscar.getSelectedItem(); // Guarda elección actual.

        localidadesDisponibles.clear(); // Vacía opciones anteriores.
        // CAMBIO 2: mantiene la opción inicial traducida al reconstruir el Spinner.
        localidadesDisponibles.add(getString(R.string.todas_las_localidades));

        for (Cliente c : todosLosClientes) { // Recorre todos los clientes cargados.
            // Comprueba que getLocalidad() exista con ese nombre en tu clase Cliente.
            String loc = c.getLocalidad(); // Obtiene la localidad del cliente.
            if (loc != null) { // Evita NullPointerException si es null.
                String limpia = loc.trim(); // Quita espacios en blanco sobrantes.
                // Añade la localidad solo si no está vacía ni repetida.
                if (!limpia.isEmpty() && !contieneIgnorandoMayusculas(localidadesDisponibles, limpia)) { // Valida única.
                    localidadesDisponibles.add(limpia); // Añade la localidad al desplegable.
                } // Cierra validación de no vacía y no duplicada.
            } // Cierra comprobación de loc != null.
        } // Cierra el bucle for.

        localidadAdapter.notifyDataSetChanged(); // Avisa al Spinner de que cambió su lista.

        // Si había una localidad seleccionada antes, intenta volver a seleccionarla.
        if (seleccionAnterior != null) { // Comprueba si había selección previa.
            int idx = buscarIndiceIgnorandoMayusculas(localidadesDisponibles, seleccionAnterior); // Busca índice.
            if (idx >= 0) { // Si sigue existiendo en la lista.
                spLocalidadBuscar.setSelection(idx); // Restaura la selección previa.
            } // Cierra comprobación de índice válido.
        } // Cierra comprobación de seleccionAnterior.
    } // Fin de actualizarSpinnerLocalidades.

    // Filtra todosLosClientes por texto de nombre y localidad seleccionada.
    private void aplicarFiltros() { // Filtra los clientes mostrados en el RecyclerView.
        String textoNombre = etBuscarCliente.getText().toString().trim().toLowerCase(); // Texto buscado.
        String localidadSeleccionada = (String) spLocalidadBuscar.getSelectedItem(); // Localidad elegida.
        // CAMBIO 3: obtiene el texto traducido de "Todas" para no filtrar cuando se elija.
        String opcionTodas = getString(R.string.todas_las_localidades);

        boolean filtrarPorLocalidad = localidadSeleccionada != null
                && !opcionTodas.equalsIgnoreCase(localidadSeleccionada);
        String locFiltro = filtrarPorLocalidad ? localidadSeleccionada.trim().toLowerCase() : ""; // Normaliza filtro.

        List<Cliente> resultado = new ArrayList<>(); // Lista filtrada que se mostrará en pantalla.
        for (Cliente c : todosLosClientes) { // Evalúa cada cliente.
            String nombre = c.getNombre() != null ? c.getNombre().toLowerCase() : ""; // Nombre en minúsculas.
            String localidad = c.getLocalidad() != null ? c.getLocalidad().toLowerCase() : ""; // Localidad en minúsculas.

            boolean coincideNombre = textoNombre.isEmpty() || nombre.contains(textoNombre); // Comprueba nombre.
            boolean coincideLocalidad = !filtrarPorLocalidad || localidad.equals(locFiltro); // Comprueba localidad.

            if (coincideNombre && coincideLocalidad) { // Si cumple ambos criterios.
                resultado.add(c); // Lo incluye en el resultado.
            } // Cierra comprobación de coincidencia.
        } // Cierra el bucle for.

        clienteItemView.setClientes(resultado); // Envía la lista filtrada a ClienteItemView.
    } // Fin de aplicarFiltros.

    // Valida el formulario e inserta un nuevo Cliente en Room.
    private void guardarNuevoCliente() { // Lee los campos, valida y guarda el nuevo cliente.
        String nombre = etNombreCliente.getText().toString().trim(); // Lee nombre sin espacios extremos.
        String direccion = etDireccionCliente.getText().toString().trim(); // Lee dirección.
        String localidad = etLocalidad.getText().toString().trim(); // Lee localidad escrita en el formulario.
        String telefonoTexto = etTelefonoCliente.getText().toString().trim(); // Lee teléfono como texto.
        String email = etEmailCliente.getText().toString().trim(); // Lee email.

        if (nombre.isEmpty()) { // El nombre es obligatorio para dar de alta.
            // CAMBIO 4: error de nombre obligatorio traducido.
            etNombreCliente.setError(getString(R.string.error_nombre_obligatorio));
            etNombreCliente.requestFocus(); // Enfoca el campo nombre.
            return; // Cancela el guardado.
        } // Cierra validación de nombre.

        if (localidad.isEmpty()) { // Comprueba que se haya introducido una localidad.
            // CAMBIO 5: error de localidad obligatoria traducido.
            etLocalidad.setError(getString(R.string.error_localidad_obligatoria));
            etLocalidad.requestFocus(); // Enfoca el campo localidad.
            return; // Cancela el guardado si falta la localidad.
        } // Cierra validación de localidad.

        int telefonoNumero = 0; // Valor por defecto si el campo de teléfono está vacío.
        if (!telefonoTexto.isEmpty()) { // Si el usuario escribió un teléfono.
            try { // Intenta convertir el texto a número entero.
                telefonoNumero = Integer.parseInt(telefonoTexto); // Convierte el texto a int.
            } catch (NumberFormatException e) { // Si no es un número entero válido.
                etTelefonoCliente.setError("Teléfono no válido"); // Marca error en el campo.
                etTelefonoCliente.requestFocus(); // Enfoca el campo teléfono.
                return; // Cancela el guardado.
            } // Cierra bloque catch.
        } // Cierra comprobación de teléfono no vacío.

        final int telFinal = telefonoNumero; // Copia final para usar dentro del hilo secundario.
        final int idUser = idUsuarioSesion > 0 ? idUsuarioSesion : 1;
        final int idDeleg = idDelegacionSesion > 0 ? idDelegacionSesion : 1;

        dbExecutor.execute(() -> { // Ejecuta inserción fuera del hilo principal.
            Cliente nuevo = new Cliente(); // Crea una nueva instancia de Cliente.
            nuevo.setIdUsuario(idUser); // Asigna el ID de usuario recibido desde MainActivity (o 1 por defecto).
            nuevo.setIdDelegacion(idDeleg); // Asigna el ID de delegación recibido desde MainActivity (o 1 por defecto).
            nuevo.setNombre(nombre); // Asigna el nombre del cliente/partner.
            nuevo.setDireccion(direccion); // Asigna la dirección.
            nuevo.setLocalidad(localidad); // Asigna la localidad introducida.
            nuevo.setTelefono(telFinal); // Asigna teléfono como int.
            nuevo.setEmail(email); // Asigna email.

            // Comprueba que "insertar(nuevo)" exista con ese nombre exacto en tu ClienteDao.
            clienteDao.insertar(nuevo); // Inserta el nuevo registro en Room.

            runOnUiThread(() -> { // Vuelve al hilo principal para limpiar y recargar.
                limpiarFormulario(); // Vacía los campos tras guardar.
                // CAMBIO 6: mensaje de confirmación traducido.
                Toast.makeText(this, getString(R.string.msg_cliente_guardado), Toast.LENGTH_SHORT).show();
                cargarClientes(); // Actualiza la lista desde Room.
            }); // Cierra runOnUiThread.
        }); // Cierra dbExecutor.execute.
    } // Fin de guardarNuevoCliente.

    // Elimina un Cliente existente en Room en segundo plano.
    private void eliminarCliente(Cliente cliente) { // Borra un cliente de la base de datos.
        dbExecutor.execute(() -> { // Ejecuta borrado fuera del hilo principal.
            // Comprueba que "eliminar(cliente)" exista con ese nombre exacto en tu ClienteDao.
            clienteDao.eliminar(cliente); // Elimina el cliente en Room.
            runOnUiThread(() -> { // Vuelve al hilo principal para avisar y refrescar.
                Toast.makeText(this, "Eliminado correctamente", Toast.LENGTH_SHORT).show(); // Confirma borrado.
                cargarClientes(); // Recarga los clientes restantes.
            }); // Cierra runOnUiThread.
        }); // Cierra dbExecutor.execute.
    } // Fin de eliminarCliente.

    // Limpia todos los campos del formulario de alta.
    private void limpiarFormulario() { // Vacía los EditText del formulario.
        etNombreCliente.setText(""); // Borra nombre.
        etDireccionCliente.setText(""); // Borra dirección.
        etLocalidad.setText(""); // Borra localidad.
        etTelefonoCliente.setText(""); // Borra teléfono.
        etEmailCliente.setText(""); // Borra email.
    } // Fin de limpiarFormulario.

    // Comprueba si una lista contiene un texto ignorando mayúsculas/minúsculas.
    private boolean contieneIgnorandoMayusculas(List<String> lista, String valor) { // Busca sin distinguir mayúsculas.
        return buscarIndiceIgnorandoMayusculas(lista, valor) >= 0; // Devuelve true si existe.
    } // Fin de contieneIgnorandoMayusculas.

    // Devuelve el índice de un texto en una lista ignorando mayúsculas/minúsculas (o -1 si no está).
    private int buscarIndiceIgnorandoMayusculas(List<String> lista, String valor) { // Busca posición de valor.
        for (int i = 0; i < lista.size(); i++) { // Recorre los elementos de la lista.
            if (lista.get(i).equalsIgnoreCase(valor)) { // Compara ignorando mayúsculas y minúsculas.
                return i; // Devuelve el índice encontrado.
            } // Cierra el if.
        } // Cierra el bucle for.
        return -1; // Indica que no se encontró el valor.
    } // Fin de buscarIndiceIgnorandoMayusculas.

    @Override // Se ejecuta al destruir definitivamente la Activity.
    protected void onDestroy() { // Limpia recursos al cerrar la Activity.
        super.onDestroy(); // Llama a la implementación de la superclase.
        dbExecutor.shutdown(); // Cierra el hilo de base de datos para evitar fugas.
    } // Fin de onDestroy.
} // Fin de la clase ClientesPartnersActivity.