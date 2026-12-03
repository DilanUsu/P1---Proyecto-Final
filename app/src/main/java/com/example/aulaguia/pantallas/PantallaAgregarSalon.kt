package com.example.aulaguia.pantallas

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.aulaguia.data.entity.Salon
import androidx.core.content.ContextCompat
import com.example.aulaguia.ui.componentes.FotoSalon
import com.example.aulaguia.ui.componentes.guardarFotoSalon
import com.example.aulaguia.ui.componentes.uriParaCamara
import com.example.aulaguia.ui.theme.CafeAcento
import com.example.aulaguia.ui.theme.CafePrimario
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAgregarSalon(
    onGuardar: (Salon) -> Unit,
    onVolver: () -> Unit,
    salonExistente: Salon? = null
) {
    val esEdicion = salonExistente != null
    var nombre by remember { mutableStateOf(salonExistente?.nombre ?: "") }
    var edificio by remember { mutableStateOf(salonExistente?.edificio ?: "") }
    var piso by remember { mutableStateOf(salonExistente?.piso ?: "") }
    var referencia by remember { mutableStateOf(salonExistente?.referencia ?: "") }
    var capacidad by remember { mutableStateOf(salonExistente?.capacidad?.takeIf { it > 0 }?.toString() ?: "") }
    var equipamiento by remember { mutableStateOf(salonExistente?.equipamiento ?: "") }
    var fotoUri by remember { mutableStateOf(salonExistente?.fotoUri) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val usarFoto: (android.net.Uri) -> Unit = { origen ->
        scope.launch { guardarFotoSalon(context, origen)?.let { fotoUri = it } }
    }
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(usarFoto)
    }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { tomada ->
        if (tomada) usarFoto(uriParaCamara(context))
    }
    val permisoCamara = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) camara.launch(uriParaCamara(context))
    }
    val tomarFoto = {
        val concedido = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (concedido) camara.launch(uriParaCamara(context)) else permisoCamara.launch(Manifest.permission.CAMERA)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (esEdicion) "Editar Salón" else "Nuevo Salón") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .imePadding()
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del salón") },
                placeholder = { Text("Ej: Aula 204, Lab Cómputo 1") },
                leadingIcon = { Icon(Icons.Rounded.MeetingRoom, null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = edificio,
                onValueChange = { edificio = it },
                label = { Text("Edificio") },
                placeholder = { Text("Ej: Edificio A, Módulo Norte") },
                leadingIcon = { Icon(Icons.Rounded.Business, null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = piso,
                onValueChange = { piso = it },
                label = { Text("Piso / Nivel") },
                placeholder = { Text("Ej: Planta baja, 2do piso") },
                leadingIcon = { Icon(Icons.Rounded.Layers, null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = referencia,
                onValueChange = { referencia = it },
                label = { Text("Referencia para encontrarlo") },
                placeholder = { Text("Ej: Al fondo del pasillo, junto a baños") },
                leadingIcon = { Icon(Icons.Rounded.Place, null) },
                supportingText = {
                    Text("Describe cómo llegar para un maestro nuevo")
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 2,
                maxLines = 3
            )

            OutlinedTextField(
                value = capacidad,
                onValueChange = { capacidad = it.filter { c -> c.isDigit() }.take(4) },
                label = { Text("Capacidad (alumnos)") },
                leadingIcon = { Icon(Icons.Rounded.People, null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            OutlinedTextField(
                value = equipamiento,
                onValueChange = { equipamiento = it },
                label = { Text("Equipamiento (opcional)") },
                placeholder = { Text("Ej: Proyector, pizarrón, aire acondicionado") },
                leadingIcon = { Icon(Icons.Rounded.Devices, null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 2,
                maxLines = 3
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val foto = fotoUri
                    if (foto != null) {
                        FotoSalon(
                            foto,
                            Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AddAPhoto, null, tint = CafeAcento)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Foto del salón o de su entrada (opcional). Ayuda a reconocerlo a la primera.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = tomarFoto, shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Rounded.PhotoCamera, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Cámara")
                        }
                        OutlinedButton(
                            onClick = {
                                galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Galería")
                        }
                        if (foto != null) {
                            TextButton(onClick = { fotoUri = null }) {
                                Text("Quitar", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val salon = Salon(
                        id = salonExistente?.id ?: 0,
                        nombre = nombre.trim(),
                        edificio = edificio.trim(),
                        piso = piso.trim(),
                        referencia = referencia.trim(),
                        capacidad = capacidad.toIntOrNull() ?: 0,
                        equipamiento = equipamiento.trim(),
                        fotoUri = fotoUri
                    )
                    onGuardar(salon)
                },
                enabled = nombre.isNotBlank() && edificio.isNotBlank()
                        && piso.isNotBlank() && referencia.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CafePrimario)
            ) {
                Icon(Icons.Rounded.Save, null, Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (esEdicion) "Guardar cambios" else "Guardar salón")
            }
        }
    }
}
