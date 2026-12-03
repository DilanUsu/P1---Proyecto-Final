package com.example.aulaguia.pantallas

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.aulaguia.avisos.Ajustes
import com.example.aulaguia.avisos.Recordatorios
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DialogoAvisos(onCerrar: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activos by remember { mutableStateOf(Ajustes.avisosActivos(context)) }
    var minutos by remember { mutableIntStateOf(Ajustes.minutosAntes(context)) }
    var mensajePrueba by remember { mutableStateOf<String?>(null) }

    var puedeNotificar by remember { mutableStateOf(Recordatorios.puedeNotificar(context)) }
    var exactas by remember { mutableStateOf(Recordatorios.alarmasExactas(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        puedeNotificar = Recordatorios.puedeNotificar(context)
        exactas = Recordatorios.alarmasExactas(context)
    }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        puedeNotificar = Recordatorios.puedeNotificar(context)
    }

    AlertDialog(
        onDismissRequest = onCerrar,
        icon = { Icon(Icons.Rounded.NotificationsActive, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("Avisos de clase") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Te avisamos antes de cada clase con el salón, el edificio y cómo llegar.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Avisos activados", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    Switch(checked = activos, onCheckedChange = { activos = it })
                }
                if (activos) {
                    Text("¿Cuánto tiempo antes?", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Ajustes.OPCIONES_MINUTOS.forEach { m ->
                            FilterChip(selected = minutos == m, onClick = { minutos = m }, label = { Text("$m min") })
                        }
                    }
                    if (!puedeNotificar) {
                        Advertencia("Las notificaciones están desactivadas para Aulateca.", "Permitir") {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !Ajustes.permisoYaPedido(context)) {
                                Ajustes.marcarPermisoPedido(context)
                                pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                context.startActivity(
                                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                )
                            }
                        }
                    }
                    if (!exactas && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Advertencia("Sin el permiso de hora exacta, el aviso puede llegar unos minutos tarde.", "Permitir") {
                            context.startActivity(
                                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:${context.packageName}".toUri())
                            )
                        }
                    }
                    TextButton(
                        onClick = {
                            scope.launch {
                                mensajePrueba = if (!Recordatorios.puedeNotificar(context)) "Primero permite las notificaciones"
                                else if (Recordatorios.probar(context)) "Aviso de prueba enviado"
                                else "No tienes grupos con días y horario"
                            }
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(Icons.Rounded.Notifications, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Enviar un aviso de prueba")
                    }
                    mensajePrueba?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                Ajustes.guardar(context, activos, minutos)
                scope.launch { Recordatorios.programar(context) }
                onCerrar()
            }) { Text("Guardar", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}

@Composable
private fun Advertencia(texto: String, accion: String, onAccion: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
        Row(Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Warning, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(Modifier.width(8.dp))
            Text(
                texto,
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            TextButton(onClick = onAccion) { Text(accion) }
        }
    }
}
