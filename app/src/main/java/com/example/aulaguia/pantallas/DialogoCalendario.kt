package com.example.aulaguia.pantallas

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aulaguia.calendario.CalendarioDisponible
import com.example.aulaguia.calendario.CalendarioTelefono
import com.example.aulaguia.data.entity.Grupo
import com.example.aulaguia.data.entity.diasDeClase
import com.example.aulaguia.util.ReglasCalendario
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val FORMATO_FECHA_LARGA = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", LOCALE_ES)

private const val CALENDARIO_LOCAL = -1L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoCalendario(
    grupos: List<Grupo>,
    onAgregar: (calendarioId: Long?, hasta: LocalDate) -> Unit,
    onQuitar: () -> Unit,
    onCerrar: () -> Unit
) {
    val context = LocalContext.current
    var permiso by remember { mutableStateOf(CalendarioTelefono.tienePermiso(context)) }
    var negado by remember { mutableStateOf(false) }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        permiso = CalendarioTelefono.tienePermiso(context)
        negado = !permiso
    }

    var calendarios by remember { mutableStateOf<List<CalendarioDisponible>?>(null) }
    var yaAgregadas by remember { mutableIntStateOf(0) }
    var elegido by remember { mutableLongStateOf(CALENDARIO_LOCAL) }
    LaunchedEffect(permiso) {
        if (!permiso) return@LaunchedEffect
        val lista = CalendarioTelefono.calendarios(context)
        calendarios = lista
        yaAgregadas = CalendarioTelefono.contarPropios(context)
        elegido = lista.firstOrNull { it.cuenta.contains("@") }?.id ?: CALENDARIO_LOCAL
    }

    val hoy = remember { LocalDate.now() }
    var hasta by remember { mutableStateOf(ReglasCalendario.finDeSemestreSugerido(hoy)) }
    var elegirFecha by remember { mutableStateOf(false) }
    val conHorario = remember(grupos) { grupos.count { it.diasDeClase() != 0 && it.horaInicio >= 0 } }
    val sinHorario = grupos.size - conHorario

    AlertDialog(
        onDismissRequest = onCerrar,
        icon = { Icon(Icons.Rounded.EventRepeat, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("Agregar al calendario") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Cada grupo se agrega como una clase que se repite cada semana, con el salón y cómo llegar.",
                    style = MaterialTheme.typography.bodyMedium
                )

                if (!permiso) {
                    Text(
                        if (negado) "Sin el permiso de calendario no se pueden agregar las clases. Puedes activarlo en los ajustes de Android."
                        else "Aulateca necesita permiso para escribir en tu calendario.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = { pedirPermiso.launch(CalendarioTelefono.PERMISOS) }) { Text("Dar permiso") }
                    return@Column
                }

                val lista = calendarios
                if (lista == null) {
                    CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                    return@Column
                }

                Text("¿En qué calendario?", style = MaterialTheme.typography.labelLarge)
                lista.forEach { cal ->
                    OpcionCalendario(
                        nombre = cal.nombre.ifBlank { cal.cuenta },
                        detalle = cal.cuenta.takeIf { it != cal.nombre },
                        color = Color(cal.color),
                        seleccionado = elegido == cal.id,
                        onElegir = { elegido = cal.id }
                    )
                }
                OpcionCalendario(
                    nombre = "Clases (Aulateca)",
                    detalle = "Solo en este teléfono, sin cuenta de Google",
                    color = Color(0xFF6D4C2E),
                    seleccionado = elegido == CALENDARIO_LOCAL,
                    onElegir = { elegido = CALENDARIO_LOCAL }
                )

                Text("¿Hasta cuándo?", style = MaterialTheme.typography.labelLarge)
                OutlinedButton(onClick = { elegirFecha = true }) {
                    Icon(Icons.Rounded.Event, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(hasta.format(FORMATO_FECHA_LARGA))
                }

                Text(
                    buildString {
                        append(if (conHorario == 1) "Se agregará 1 grupo." else "Se agregarán $conHorario grupos.")
                        if (sinHorario > 0) append(" $sinHorario sin días u horario no se incluyen.")
                        if (yaAgregadas > 0) append(" Las clases que agregaste antes se reemplazan, no se duplican.")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (yaAgregadas > 0) {
                    TextButton(
                        onClick = {
                            onQuitar()
                            onCerrar()
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(Icons.Rounded.EventBusy, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(6.dp))
                        Text("Quitar mis clases del calendario", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = permiso && calendarios != null && conHorario > 0,
                onClick = {
                    onAgregar(elegido.takeIf { it != CALENDARIO_LOCAL }, hasta)
                    onCerrar()
                }
            ) { Text("Agregar", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )

    if (elegirFecha) {
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = hasta.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) =
                    !Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate().isBefore(hoy)
            }
        )
        DatePickerDialog(
            onDismissRequest = { elegirFecha = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let {
                        hasta = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    elegirFecha = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { elegirFecha = false }) { Text("Cancelar") } }
        ) {
            DatePicker(state = estado, title = { Text("Último día de clases", Modifier.padding(start = 24.dp, top = 16.dp)) })
        }
    }
}

@Composable
private fun OpcionCalendario(
    nombre: String,
    detalle: String?,
    color: Color,
    seleccionado: Boolean,
    onElegir: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected = seleccionado, onClick = onElegir, role = Role.RadioButton)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = seleccionado, onClick = null)
        Spacer(Modifier.width(8.dp))
        Box(Modifier.size(12.dp).background(color, CircleShape))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(nombre, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            detalle?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
