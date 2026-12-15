package com.dm3.decasportapp; // Paquete principal de la app

import android.app.DatePickerDialog; // Calendario para elegir la fecha
import android.app.TimePickerDialog; // Reloj para elegir la hora
import android.content.Intent;       // Intent para leer los extras que manda el menú
import android.os.Bundle;            // Datos de estado de la Activity
import android.view.View;            // Clase base de las vistas
import android.widget.ArrayAdapter;  // Adaptador sencillo para el Spinner de partners
import android.widget.EditText;      // Campo de texto
import android.widget.Spinner;       // Lista desplegable
import android.widget.TextView;      // Etiqueta de texto
import android.widget.Toast;         // Mensaje corto en pantalla

import androidx.appcompat.app.AlertDialog;        // Ventana de diálogo
import androidx.appcompat.app.AppCompatActivity;  // Clase base de las pantallas
import androidx.recyclerview.widget.LinearLayoutManager; // Lista vertical
import androidx.recyclerview.widget.RecyclerView;        // Lista reciclable

import com.dm3.decasportapp.db.AppDatabase;       // Base de datos Room
import com.dm3.decasportapp.db.Cliente;           // Partner (tabla clientes)
import com.dm3.decasportapp.db.Visita;            // Visita (tabla visitas)
import com.dm3.decasportapp.db.VisitaConCliente;  // Visita + nombre y tipo del partner
import com.dm3.decasportapp.db.VisitaDao;         // Operaciones sobre la tabla visitas
import com.google.android.material.appbar.MaterialToolbar;               // Barra superior con el botón atrás
import com.google.android.material.button.MaterialButton;                // Botón de Material
import com.google.android.material.button.MaterialButtonToggleGroup;     // Grupo de botones Hoy / Semana / Todas

import java.time.DayOfWeek;                 // Lunes, martes...
import java.time.LocalDate;                 // Fecha sin hora
import java.time.LocalTime;                 // Hora sin fecha
import java.time.format.DateTimeFormatter;  // Formatos de fecha y hora
import java.util.ArrayList;                 // Lista dinámica
import java.util.List;                      // Interfaz de lista
import java.util.concurrent.ExecutorService; // Hilo secundario para la base de datos
import java.util.concurrent.Executors;       // Crea el hilo secundario

/**
 * AGENDA Y GESTIÓN DE VISITAS del comercial.
 * - Consultar: lista de visitas de hoy, de esta semana o todas, ordenadas por fecha y hora.
 * - Registrar: botón "Nueva visita" -> diálogo con partner, fecha, hora y notas.
 * - Gestionar: marcar una visita como realizada/pendiente y borrarla.
 * Las visitas se guardan en la tabla "visitas" de Room (SQLite), asociadas al comercial conectado.
 */
public class AgendaActivity extends AppCompatActivity implements VisitaAdapter.AccionesVisita {

    // Periodos del filtro
    private static final int FILTRO_HOY = 0;
    private static final int FILTRO_SEMANA = 1;
    private static final int FILTRO_TODAS = 2;

    private static final DateTimeFormatter FORMATO_BD = DateTimeFormatter.ISO_LOCAL_DATE;            // yyyy-MM-dd (como se guarda)
    private static final DateTimeFormatter FORMATO_PANTALLA = DateTimeFormatter.ofPattern("dd/MM/yyyy"); // Como se muestra
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");          // Hora 24h

    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor(); // Hilo para Room (no se puede usar en el hilo principal)

    private int idUsuarioSesion = -1;    // Id del comercial conectado (llega desde MainActivity)
    private int idDelegacionSesion = -1; // Id de su delegación (llega desde MainActivity)
    private int filtroActual = FILTRO_HOY; // Periodo que se está viendo

    private VisitaDao visitaDao;       // Acceso a la tabla visitas
    private VisitaAdapter adapter;     // Adaptador de la lista
    private TextView tvAgendaVacia;    // Mensaje "no hay visitas"

    @Override
    protected void onCreate(Bundle savedInstanceState) { // Se ejecuta al crearse la pantalla
        super.onCreate(savedInstanceState);               // Obligatorio: llama al onCreate de la clase padre
        setContentView(R.layout.activity_agenda);         // Carga res/layout/activity_agenda.xml

        Intent intent = getIntent();                                       // Intent con el que se abrió esta pantalla
        if (intent != null) {                                              // Comprueba que exista
            idUsuarioSesion = intent.getIntExtra("USUARIO_ID", -1);         // Lee USUARIO_ID (-1 si no llegó)
            idDelegacionSesion = intent.getIntExtra("DELEGACION_ID", -1);   // Lee DELEGACION_ID (-1 si no llegó)
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbarAgenda); // Barra superior del layout
        toolbar.setNavigationOnClickListener(v -> finish());          // La flecha atrás vuelve al menú

        visitaDao = AppDatabase.getInstance(getApplicationContext()).visitaDao(); // DAO de visitas

        // Lista de visitas
        RecyclerView rvVisitas = findViewById(R.id.rvVisitas);       // Enlaza con el RecyclerView
        rvVisitas.setLayoutManager(new LinearLayoutManager(this));   // Una visita debajo de otra
        adapter = new VisitaAdapter(this);                           // Esta pantalla recibe los clics de cada visita
        rvVisitas.setAdapter(adapter);                               // Conecta adaptador y lista
        tvAgendaVacia = findViewById(R.id.tvAgendaVacia);            // Mensaje de lista vacía

        // Filtro Hoy / Esta semana / Todas
        MaterialButtonToggleGroup grupoFiltro = findViewById(R.id.grupoFiltro);
        grupoFiltro.addOnButtonCheckedListener((grupo, idBoton, marcado) -> {
            if (!marcado) return;                                          // Solo interesa el botón que se marca
            if (idBoton == R.id.btnFiltroSemana) filtroActual = FILTRO_SEMANA;
            else if (idBoton == R.id.btnFiltroTodas) filtroActual = FILTRO_TODAS;
            else filtroActual = FILTRO_HOY;
            cargarVisitas();                                               // Recarga la lista con el nuevo periodo
        });

        // Botón flotante: nueva visita
        findViewById(R.id.fabNuevaVisita).setOnClickListener(v -> abrirDialogoNuevaVisita());

        cargarVisitas(); // Primera carga (filtro Hoy)
    }

    /** Lee de Room las visitas del periodo elegido y las pinta en la lista. */
    private void cargarVisitas() {
        LocalDate hoy = LocalDate.now();              // Fecha de hoy
        LocalDate lunes = hoy.with(DayOfWeek.MONDAY); // Lunes de esta semana
        final String desde;                           // Inicio del rango (yyyy-MM-dd)
        final String hasta;                           // Fin del rango (yyyy-MM-dd)
        if (filtroActual == FILTRO_HOY) {             // Solo hoy
            desde = hoy.format(FORMATO_BD);
            hasta = hoy.format(FORMATO_BD);
        } else if (filtroActual == FILTRO_SEMANA) {   // De lunes a domingo de esta semana
            desde = lunes.format(FORMATO_BD);
            hasta = lunes.plusDays(6).format(FORMATO_BD);
        } else {                                      // Todas: sin límite de fechas
            desde = "0000-01-01";
            hasta = "9999-12-31";
        }

        dbExecutor.execute(() -> { // Consulta en el hilo secundario
            List<VisitaConCliente> visitas = visitaDao.obtenerEntreFechas(idUsuarioSesion, desde, hasta);
            runOnUiThread(() -> { // Vuelve al hilo principal para tocar la pantalla
                adapter.setVisitas(visitas);                                                   // Pinta la lista
                tvAgendaVacia.setVisibility(visitas.isEmpty() ? View.VISIBLE : View.GONE);     // Mensaje si está vacía
            });
        });
    }

    /** Carga los partners del comercial y, si tiene alguno, abre el formulario de nueva visita. */
    private void abrirDialogoNuevaVisita() {
        dbExecutor.execute(() -> {
            List<Cliente> partners = AppDatabase.getInstance(getApplicationContext())
                    .clienteDao().obtenerPorUsuario(idUsuarioSesion); // Partners de este comercial
            runOnUiThread(() -> {
                if (partners.isEmpty()) { // No se puede programar una visita sin partners
                    Toast.makeText(this, R.string.agenda_sin_partners, Toast.LENGTH_LONG).show();
                } else {
                    mostrarDialogoNuevaVisita(partners);
                }
            });
        });
    }

    /** Diálogo con partner, fecha, hora y notas. Al pulsar Guardar inserta la visita en Room. */
    private void mostrarDialogoNuevaVisita(List<Cliente> partners) {
        View vista = getLayoutInflater().inflate(R.layout.dialog_nueva_visita, null); // Infla el formulario
        Spinner spPartner = vista.findViewById(R.id.spPartnerVisita);
        MaterialButton btnFecha = vista.findViewById(R.id.btnElegirFecha);
        MaterialButton btnHora = vista.findViewById(R.id.btnElegirHora);
        EditText etNotas = vista.findViewById(R.id.etNotasVisita);

        // Spinner con los nombres de los partners (misma posición que en la lista "partners")
        List<String> nombres = new ArrayList<>();
        for (Cliente c : partners) nombres.add(c.getNombre());
        ArrayAdapter<String> adaptadorPartners = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, nombres);
        adaptadorPartners.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPartner.setAdapter(adaptadorPartners);

        // Fecha y hora elegidas (por defecto: hoy y la siguiente hora en punto). Arrays de 1 para poder cambiarlas dentro de las lambdas.
        final LocalDate[] fecha = {LocalDate.now()};
        final LocalTime[] hora = {LocalTime.now().plusHours(1).withMinute(0).withSecond(0).withNano(0)};
        btnFecha.setText(fecha[0].format(FORMATO_PANTALLA));
        btnHora.setText(hora[0].format(FORMATO_HORA));

        btnFecha.setOnClickListener(b -> new DatePickerDialog(this, (picker, anio, mes, dia) -> {
            fecha[0] = LocalDate.of(anio, mes + 1, dia);              // DatePicker cuenta los meses desde 0
            btnFecha.setText(fecha[0].format(FORMATO_PANTALLA));
        }, fecha[0].getYear(), fecha[0].getMonthValue() - 1, fecha[0].getDayOfMonth()).show());

        btnHora.setOnClickListener(b -> new TimePickerDialog(this, (picker, h, m) -> {
            hora[0] = LocalTime.of(h, m);
            btnHora.setText(hora[0].format(FORMATO_HORA));
        }, hora[0].getHour(), hora[0].getMinute(), true).show()); // true = formato 24 horas

        new AlertDialog.Builder(this)
                .setTitle(R.string.agenda_nueva_visita)
                .setView(vista)
                .setNegativeButton(R.string.agenda_cancelar, null)
                .setPositiveButton(R.string.agenda_guardar, (dialogo, boton) -> {
                    Visita visita = new Visita();                                              // Nueva fila
                    visita.idUsuario = idUsuarioSesion;                                         // Comercial conectado
                    visita.idCliente = partners.get(spPartner.getSelectedItemPosition()).getIdCliente(); // Partner elegido
                    visita.fecha = fecha[0].format(FORMATO_BD);                                 // yyyy-MM-dd
                    visita.hora = hora[0].format(FORMATO_HORA);                                 // HH:mm
                    visita.notas = etNotas.getText().toString().trim();                         // Notas (puede ir vacío)
                    visita.estado = Visita.ESTADO_PENDIENTE;                                    // Las visitas nuevas están pendientes
                    dbExecutor.execute(() -> {
                        visitaDao.insertar(visita); // Guarda en SQLite
                        runOnUiThread(() -> {
                            Toast.makeText(this, R.string.agenda_visita_guardada, Toast.LENGTH_SHORT).show();
                            cargarVisitas(); // Recarga la lista
                        });
                    });
                })
                .show();
    }

    /** Botón del check: cambia la visita entre pendiente y realizada. */
    @Override
    public void cambiarEstado(VisitaConCliente item) {
        Visita v = item.visita;
        v.estado = Visita.ESTADO_REALIZADA.equals(v.estado) ? Visita.ESTADO_PENDIENTE : Visita.ESTADO_REALIZADA;
        dbExecutor.execute(() -> {
            visitaDao.actualizar(v);           // Guarda el nuevo estado
            runOnUiThread(this::cargarVisitas); // Repinta
        });
    }

    /** Botón de la papelera: pide confirmación y borra la visita. */
    @Override
    public void borrar(VisitaConCliente item) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.agenda_borrar)
                .setMessage(getString(R.string.agenda_borrar_confirmar, item.nombreCliente))
                .setNegativeButton(R.string.agenda_cancelar, null)
                .setPositiveButton(R.string.agenda_borrar, (dialogo, boton) -> dbExecutor.execute(() -> {
                    visitaDao.eliminar(item.visita);    // Borra de SQLite
                    runOnUiThread(this::cargarVisitas); // Repinta
                }))
                .show();
    }

    @Override
    protected void onDestroy() {   // Al cerrar la pantalla
        super.onDestroy();
        dbExecutor.shutdown();     // Cierra el hilo de base de datos para evitar fugas
    }
}
