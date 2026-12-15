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

import com.dm3.decasportapp.api.ClientesApi; // Clase que conecta con /decasport/clientesApp por HTTP.
import com.dm3.decasportapp.db.AppDatabase; // Base de datos Room de la aplicación.
import com.dm3.decasportapp.db.Cliente; // Entidad Cliente de Room.
import com.dm3.decasportapp.db.ClienteDao; // Interfaz DAO con consultas/operaciones sobre Cliente.
import com.google.android.material.appbar.MaterialToolbar; // Barra superior de Material Design.
import com.google.android.material.button.MaterialButton; // Botón de Material Design.

import java.util.ArrayList; // Lista dinámica en memoria.
import java.util.List; // Interfaz genérica de listas.
import java.util.concurrent.ExecutorService; // Ejecutor para tareas en hilo secundario.
import java.util.concurrent.Executors; // Fábrica de ejecutores de hilos.

// Actividad principal para consultar, filtrar, editar y dar de alta clientes/partners.
public class ClientesPartnersActivity extends AppCompatActivity { // Declara la clase pública ClientesPartnersActivity.

    // Hilo único en segundo plano para no bloquear la UI al leer/escribir en Room o red.
    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor(); // Ejecutor en segundo plano.
    // Lista completa en memoria para filtrar rápido por nombre, localidad o ambos.
    private final List<Cliente> todosLosClientes = new ArrayList<>(); // Almacena todos los clientes cargados.
    // Lista de valores disponibles en el Spinner de localidades.
    private final List<String> localidadesDisponibles = new ArrayList<>(); // Almacena las opciones del Spinner.

    private ClienteDao clienteDao; // Acceso a la base de datos de clientes.
    private ClienteItemView clienteItemView; // Adaptador/vista de fila renombrado a ClienteItemView.
    private ArrayAdapter<String> localidadAdapter; // Adaptador para poblar el Spinner.

    private EditText etBuscarCliente; // Campo de búsqueda por nombre.
    private Spinner spLocalidadBuscar; // Desplegable de filtro por localidad.
    private EditText etNombreCliente; // Campo de alta/edición: nombre del cliente/partner.
    private EditText etDireccionCliente; // Campo de alta/edición: dirección.
    private EditText etLocalidad; // Campo de alta/edición: localidad del cliente/partner.
    private EditText etTelefonoCliente; // Campo de alta/edición: teléfono.
    private EditText etEmailCliente; // Campo de alta/edición: correo electrónico.
    private MaterialButton btnDarDeAlta; // Botón reutilizado para dar de alta o guardar cambios.

    private Cliente clienteEnEdicion = null; // Guarda el cliente actual al editar; null si es alta nueva.
    private CharSequence textoBotonOriginal; // Guarda el texto inicial del botón para restaurarlo.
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
        btnDarDeAlta = findViewById(R.id.btnDarDeAlta); // Enlaza el botón principal.
        textoBotonOriginal = btnDarDeAlta.getText(); // Guarda el texto original del botón en el idioma actual.

        configurarSpinnerLocalidades(); // Prepara el desplegable de localidades.
        configurarRecyclerView(); // Prepara la lista y las acciones de editar/eliminar.
        configurarListeners(); // Conecta búsqueda, filtro y botón de guardar/alta.

        // Carga los registros existentes desde la API (con respaldo en Room) al abrir la pantalla.
        cargarClientes(); // Dispara la lectura inicial de clientes.
    } // Fin de onCreate.

    // Configura el Spinner con la opción inicial traducida ("Todas" / "Guztiak" / "All").
    private void configurarSpinnerLocalidades() { // Inicializa el adaptador de localidades.
        localidadesDisponibles.add(getString(R.string.todas_las_localidades)); // Añade opción inicial traducida.
        localidadAdapter = new ArrayAdapter<>( // Crea el adaptador con el diseño estándar de Spinner.
                this, // Contexto de la Activity actual.
                android.R.layout.simple_spinner_item, // Layout para el elemento seleccionado.
                localidadesDisponibles // Lista de localidades a mostrar.
        ); // Cierra el constructor de ArrayAdapter.
        localidadAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item); // Layout desplegable.
        spLocalidadBuscar.setAdapter(localidadAdapter); // Asigna el adaptador al Spinner.
    } // Fin de configurarSpinnerLocalidades.

    // Configura el RecyclerView y el listener de cada fila usando ClienteItemView.
    private void configurarRecyclerView() { // Prepara la lista de clientes en pantalla.
        RecyclerView rvClientes = findViewById(R.id.rvClientesPartners); // Busca el RecyclerView en el XML.
        rvClientes.setLayoutManager(new LinearLayoutManager(this)); // Lista vertical estándar.

        clienteItemView = new ClienteItemView(new ClienteItemView.OnClienteActionListener() { // Crea listener de fila.
            @Override // Se ejecuta al pulsar el botón de editar en una fila de la lista.
            public void onEditar(Cliente cliente) { // Recibe el cliente seleccionado.
                clienteEnEdicion = cliente; // Marca que estamos editando este cliente concreto.
                etNombreCliente.setText(cliente.getNombre()); // Rellena el campo nombre.
                etDireccionCliente.setText(cliente.getDireccion()); // Rellena el campo dirección.
                etLocalidad.setText(cliente.getLocalidad() != null ? cliente.getLocalidad() : ""); // Rellena localidad.
                String telTexto = cliente.getTelefono() > 0 ? String.valueOf(cliente.getTelefono()) : ""; // Texto tel.
                etTelefonoCliente.setText(telTexto); // Rellena el campo teléfono.
                etEmailCliente.setText(cliente.getEmail()); // Rellena el campo email.
                btnDarDeAlta.setText(R.string.btn_guardar_cambios); // Cambia el botón a "Guardar cambios" traducido.
                Toast.makeText(ClientesPartnersActivity.this, // Avisa qué cliente se está editando.
                        "Editando: " + cliente.getNombre(), Toast.LENGTH_SHORT).show(); // Muestra Toast.
            } // Fin de onEditar.

            @Override // Se ejecuta al pulsar el icono de eliminar en una fila.
            public void onEliminar(Cliente cliente) { // Recibe el cliente seleccionado para eliminar.
                eliminarCliente(cliente); // Lanza el borrado del cliente seleccionado.
            } // Fin de onEliminar.
        }); // Cierra la creación de ClienteItemView.
        rvClientes.setAdapter(clienteItemView); // Conecta ClienteItemView al RecyclerView.
    } // Fin de configurarRecyclerView.

    // Registra los listeners de texto, selección de localidad y botón de guardar/alta.
    private void configurarListeners() { // Conecta los eventos de la interfaz.
        etBuscarCliente.addTextChangedListener(new TextWatcher() { // Añade escuchador al EditText de búsqueda.
            @Override // Antes de cambiar el texto.
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { } // Sin acción previa.

            @Override // Mientras cambia el texto, reaplica los filtros combinados.
            public void onTextChanged(CharSequence s, int start, int before, int count) { // Al cambiar el texto.
                aplicarFiltros(); // Refresca la lista filtrada.
            } // Fin de onTextChanged.

            @Override // Después de cambiar el texto.
            public void afterTextChanged(Editable s) { } // Sin acción posterior.
        }); // Cierra el TextWatcher.

        spLocalidadBuscar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // Listener del Spinner.
            @Override // Al seleccionar un elemento del Spinner.
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { // Al elegir opción.
                aplicarFiltros(); // Refresca la lista filtrada por localidad y nombre.
            } // Fin de onItemSelected.

            @Override // Si no hay selección.
            public void onNothingSelected(AdapterView<?> parent) { } // Sin acción si no hay selección.
        }); // Cierra el OnItemSelectedListener.

        btnDarDeAlta.setOnClickListener(v -> guardarNuevoCliente()); // Llama a guardarNuevoCliente al pulsar.
    } // Fin de configurarListeners.

    // Lee los clientes desde la API en segundo plano; si falla (red o servidor caído), usa Room como respaldo.
    private void cargarClientes() { // Consulta los clientes desde la API o, en su defecto, desde Room.
        dbExecutor.execute(() -> { // Ejecuta el trabajo en un hilo secundario para no bloquear la UI.
            List<Cliente> clientesObtenidos = null; // Lista donde se guardarán los clientes obtenidos.
            boolean vinoDeApi = false; // Indica si los datos llegaron correctamente desde la API.

            try { // Intenta obtener los datos actualizados desde el servidor remoto.
                clientesObtenidos = ClientesApi.descargarClientes(); // Llama al GET de /decasport/clientesApp.
                vinoDeApi = true; // Marca que la descarga desde la API tuvo éxito.
            } catch (Exception e) { // Si falla la red, el servidor está caído o da error HTTP...
                clientesObtenidos = clienteDao.obtenerTodos(); // ...lee los clientes guardados en Room como respaldo.
            } // Cierra el bloque try-catch.

            final List<Cliente> listaFinal = clientesObtenidos; // Copia final para usar dentro de runOnUiThread.
            final boolean desdeApi = vinoDeApi; // Copia final del indicador de origen para la UI.

            runOnUiThread(() -> { // Vuelve al hilo principal (UI) para actualizar la pantalla con seguridad.
                todosLosClientes.clear(); // Limpia la lista en memoria antes de cargar los nuevos datos.
                if (listaFinal != null) { // Comprueba que la lista no sea nula antes de añadir elementos.
                    todosLosClientes.addAll(listaFinal); // Guarda la copia actualizada de clientes en memoria.
                } // Cierra el if de listaFinal.
                actualizarSpinnerLocalidades(); // Refresca las localidades disponibles en el desplegable.
                aplicarFiltros(); // Reaplica los filtros de búsqueda por nombre y localidad sobre la lista.

                if (!desdeApi) { // Si no se pudo cargar desde la API (se usó Room como respaldo)...
                    Toast.makeText( // Muestra un aviso breve en pantalla al usuario.
                            ClientesPartnersActivity.this, // Contexto de la Activity actual.
                            "Sin conexión con el servidor: mostrando datos locales", // Mensaje de respaldo local.
                            Toast.LENGTH_SHORT // Duración corta del Toast.
                    ).show(); // Muestra el mensaje en pantalla.
                } // Cierra el if de aviso cuando no viene de la API.
            }); // Cierra runOnUiThread.
        }); // Cierra dbExecutor.execute.
    } // Fin de cargarClientes.

    // Rellena el Spinner con localidades únicas sin repetir mayúsculas/minúsculas.
    private void actualizarSpinnerLocalidades() { // Reconstruye la lista de opciones del Spinner.
        String seleccionAnterior = (String) spLocalidadBuscar.getSelectedItem(); // Guarda elección actual.

        localidadesDisponibles.clear(); // Vacía opciones anteriores.
        localidadesDisponibles.add(getString(R.string.todas_las_localidades)); // Añade opción inicial traducida.

        for (Cliente c : todosLosClientes) { // Recorre todos los clientes cargados.
            String loc = c.getLocalidad(); // Obtiene la localidad del cliente.
            if (loc != null) { // Evita NullPointerException si es null.
                String limpia = loc.trim(); // Quita espacios en blanco sobrantes.
                if (!limpia.isEmpty() && !contieneIgnorandoMayusculas(localidadesDisponibles, limpia)) { // Valida única.
                    localidadesDisponibles.add(limpia); // Añade la localidad al desplegable.
                } // Cierra validación de no vacía y no duplicada.
            } // Cierra comprobación de loc != null.
        } // Cierra el bucle for.

        localidadAdapter.notifyDataSetChanged(); // Avisa al Spinner de que cambió su lista.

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
        String opcionTodas = getString(R.string.todas_las_localidades); // Texto traducido de opción "Todas".

        boolean filtrarPorLocalidad = localidadSeleccionada != null
                && !opcionTodas.equalsIgnoreCase(localidadSeleccionada); // Comprueba si hay filtro de localidad.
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

    // Valida el formulario y guarda un cliente nuevo o actualiza el que está en edición.
    private void guardarNuevoCliente() { // Lee campos, valida y guarda en API y Room.
        String nombre = etNombreCliente.getText().toString().trim(); // Lee nombre sin espacios sobrantes.
        String direccion = etDireccionCliente.getText().toString().trim(); // Lee dirección.
        String localidad = etLocalidad.getText().toString().trim(); // Lee localidad.
        String telefonoTexto = etTelefonoCliente.getText().toString().trim(); // Lee teléfono como texto.
        String email = etEmailCliente.getText().toString().trim(); // Lee email.

        if (nombre.isEmpty()) { // Comprueba que el nombre no esté vacío.
            etNombreCliente.setError(getString(R.string.error_nombre_obligatorio)); // Error traducido.
            etNombreCliente.requestFocus(); // Pone el foco en nombre.
            return; // Cancela si está vacío.
        } // Fin validación nombre.

        if (localidad.isEmpty()) { // Comprueba que la localidad no esté vacía.
            etLocalidad.setError(getString(R.string.error_localidad_obligatoria)); // Error traducido.
            etLocalidad.requestFocus(); // Pone el foco en localidad.
            return; // Cancela si está vacía.
        } // Fin validación localidad.

        int telefonoNumero = 0; // Valor por defecto si no se escribe teléfono.
        if (!telefonoTexto.isEmpty()) { // Si hay texto en teléfono...
            try { // Intenta convertirlo a entero.
                telefonoNumero = Integer.parseInt(telefonoTexto); // Convierte String a int.
            } catch (NumberFormatException e) { // Si no es un número válido...
                etTelefonoCliente.setError("Teléfono no válido"); // Muestra error en el campo.
                etTelefonoCliente.requestFocus(); // Pone el foco en teléfono.
                return; // Cancela el guardado.
            } // Fin catch.
        } // Fin validación teléfono.

        final int telFinal = telefonoNumero; // Copia final para usar dentro del hilo secundario.
        final int idUser = idUsuarioSesion > 0 ? idUsuarioSesion : 1; // ID usuario activo (o 1).
        final int idDeleg = idDelegacionSesion > 0 ? idDelegacionSesion : 1; // ID delegación activa (o 1).

        dbExecutor.execute(() -> { // Ejecuta red y base de datos fuera del hilo principal.
            if (clienteEnEdicion != null) { // Si estamos editando un cliente existente...
                clienteEnEdicion.setNombre(nombre); // Actualiza nombre.
                clienteEnEdicion.setDireccion(direccion); // Actualiza dirección.
                clienteEnEdicion.setLocalidad(localidad); // Actualiza localidad.
                clienteEnEdicion.setTelefono(telFinal); // Actualiza teléfono.
                clienteEnEdicion.setEmail(email); // Actualiza email.

                boolean okApi = false; // Indica si el PUT en el servidor salió bien.
                try { // Intenta actualizar en la API.
                    ClientesApi.actualizarCliente(clienteEnEdicion); // Envía PUT al servidor.
                    okApi = true; // Marca éxito en API.
                } catch (Exception ignored) { // Si falla la red, sigue para guardar en Room.
                } // Fin try-catch PUT.

                clienteDao.actualizar(clienteEnEdicion); // Actualiza el registro en Room.
                final boolean enApi = okApi; // Copia final para el hilo principal.

                runOnUiThread(() -> { // Vuelve al hilo de interfaz.
                    limpiarFormulario(); // Limpia campos y restaura el botón.
                    Toast.makeText(this, // Muestra aviso de guardado.
                            enApi ? getString(R.string.msg_cliente_guardado) : "Actualizado solo en local",
                            Toast.LENGTH_SHORT).show(); // Muestra Toast.
                    cargarClientes(); // Recarga la lista para ver el cambio en pantalla.
                }); // Fin runOnUiThread.
            } else { // Si clienteEnEdicion es null, es un cliente nuevo...
                Cliente nuevo = new Cliente(); // Crea objeto Cliente nuevo.
                nuevo.setIdUsuario(idUser); // Asigna usuario.
                nuevo.setIdDelegacion(idDeleg); // Asigna delegación.
                nuevo.setNombre(nombre); // Asigna nombre.
                nuevo.setDireccion(direccion); // Asigna dirección.
                nuevo.setLocalidad(localidad); // Asigna localidad.
                nuevo.setTelefono(telFinal); // Asigna teléfono.
                nuevo.setEmail(email); // Asigna email.

                Cliente paraRoom = nuevo; // Objeto que se guardará en Room.
                boolean okApi = false; // Indica si el POST en el servidor salió bien.
                try { // Intenta crear en la API.
                    paraRoom = ClientesApi.crearCliente(nuevo); // Envía POST y obtiene ID del servidor.
                    okApi = true; // Marca éxito en API.
                } catch (Exception ignored) { // Si falla la red, guarda al menos en Room.
                } // Fin try-catch POST.

                clienteDao.insertar(paraRoom); // Inserta en Room.
                final boolean enApi = okApi; // Copia final para el hilo principal.

                runOnUiThread(() -> { // Vuelve al hilo de interfaz.
                    limpiarFormulario(); // Limpia campos y restaura el botón.
                    Toast.makeText(this, // Muestra aviso de guardado.
                            enApi ? getString(R.string.msg_cliente_guardado) : "Guardado solo en local",
                            Toast.LENGTH_SHORT).show(); // Muestra Toast.
                    cargarClientes(); // Recarga la lista para mostrar el nuevo cliente.
                }); // Fin runOnUiThread.
            } // Fin if-else.
        }); // Fin dbExecutor.execute.
    } // Fin de guardarNuevoCliente.

    // Elimina un Cliente existente en Room en segundo plano.
    private void eliminarCliente(Cliente cliente) { // Borra un cliente de la base de datos.
        dbExecutor.execute(() -> { // Ejecuta borrado fuera del hilo principal.
            clienteDao.eliminar(cliente); // Elimina el cliente en Room.
            runOnUiThread(() -> { // Vuelve al hilo principal para avisar y refrescar.
                Toast.makeText(this, "Eliminado correctamente", Toast.LENGTH_SHORT).show(); // Confirma borrado.
                cargarClientes(); // Recarga los clientes restantes.
            }); // Cierra runOnUiThread.
        }); // Cierra dbExecutor.execute.
    } // Fin de eliminarCliente.

    // Limpia los campos del formulario y sale del modo edición.
    private void limpiarFormulario() { // Resetea formulario y estado de edición.
        clienteEnEdicion = null; // Vuelve a modo alta nueva.
        if (textoBotonOriginal != null) { // Si se guardó el texto inicial...
            btnDarDeAlta.setText(textoBotonOriginal); // ...lo restaura en el botón.
        } // Fin del if.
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
        dbExecutor.shutdown(); // Cierra limpiamente el ejecutor de hilos.
    } // Fin de onDestroy.
} // Fin de la clase ClientesPartnersActivity.