# Aulateca

App para Android que guía a los maestros a sus salones de clase. Junta en el celular los grupos que da el maestro, los salones donde enseña y cómo llegar a cada uno, con un calendario de clases, avisos antes de cada clase y notas compartidas por salón.

- **Prototipo en Figma:** https://www.figma.com/design/8lCYUD3tIqAAHkENYuUP70
- **Prototipo navegable:** https://www.figma.com/proto/8lCYUD3tIqAAHkENYuUP70

## Funciones

- Inicio de sesión, registro y cuenta de demostración con guía paso a paso.
- Calendario mensual con las clases de cada día (vista normal y compacta).
- Grupos: buscar, agregar, editar y eliminar (días y horario con reloj).
- Salones: directorio con edificio, piso, referencia, capacidad y equipo; notas por salón; foto con cámara o galería; código QR para compartir y escanear.
- Avisos de clase 5, 10, 15 o 30 minutos antes.
- Exportar las clases al calendario del teléfono.
- Respaldo para exportar e importar, y opción para vaciar todos los datos.
- Perfil, widget "Próxima clase" y modo oscuro.

## Requisitos

- Android Studio (versión reciente) con JDK 17 o superior.
- Teléfono o emulador con Android 8.0 (API 26) o superior.

## Cómo correr el proyecto

1. Clonar el repositorio:
   ```
   git clone https://github.com/DilanUsu/P1---Proyecto-Final.git
   ```
2. Abrir la carpeta en Android Studio y esperar a que Gradle sincronice.
3. Elegir un emulador o conectar un teléfono y presionar **Run**.
4. En la pantalla de inicio, tocar **Probar la demostración** para entrar con datos de ejemplo.

## Estructura del proyecto

```
app/src/main/java/com/example/aulaguia/
├── MainActivity.kt          Actividad principal y navegación entre pantallas
├── AulaViewModel.kt         Lógica de la app (qué pasa al tocar cada botón)
├── navegacion/              Rutas de las pantallas
├── pantallas/               Pantallas: login, registro, inicio, grupos, salones, detalle, perfil
├── ui/componentes/          Piezas reutilizables: avatar, foto del salón, guía de la demo, avisos
├── ui/theme/                Colores, tipografía y tema claro/oscuro
├── data/                    Base de datos Room: entidades, DAO, migraciones, respaldo y seguridad
├── avisos/                  Notificaciones y alarmas antes de cada clase
├── calendario/              Envío de clases al calendario del teléfono
├── clasico/                 Actividad con Fragmento y RecyclerView (Lista de grupos)
├── widget/                  Widget "Próxima clase"
└── util/                    Horarios, agenda y códigos QR
```

## Componentes de Android que usa

| Componente | Dónde se usa |
|---|---|
| Intent | Compartir el código QR (`ACTION_SEND`), abrir los ajustes de notificaciones, abrir la app desde un aviso (`PendingIntent`), alarmas con `BroadcastReceiver`, cámara, galería y selector de archivos |
| RecyclerView | Pantalla "Lista de grupos" (`clasico/GruposAdapter.kt`), que se abre con el botón de lista en Mis grupos. Las demás listas usan `LazyColumn` |
| Fragmento | `ListaGruposFragment` dentro de `ListaGruposActivity`, abierta con un Intent explícito. El resto de las pantallas son composables dentro de un `NavHost` |
| Toast | Mensajes al iniciar sesión, crear cuenta, guardar o actualizar grupos y salones, agregar notas, actualizar el perfil y cerrar sesión |
| Notificaciones y alarmas | Avisos antes de cada clase |
| Room | Base de datos local de usuarios, salones, grupos y notas |
| Glance | Widget de pantalla de inicio |
| ZXing | Crear y leer los códigos QR |

## Tecnologías

Kotlin, Jetpack Compose, Navigation Compose, Room, Jetpack Glance, ZXing, Kotlin Serialization y PBKDF2 para cifrar contraseñas.

## Compilación automática

Cada vez que se sube un cambio a `main`, GitHub Actions compila la app y corre las pruebas (`.github/workflows/android.yml`). El APK queda disponible en la pestaña **Actions** del repositorio.

## Pruebas

La carpeta `app/src/test` tiene 30 pruebas automáticas (avisos y widget, QR, horarios, calendario, respaldo y contraseñas). Se corren desde Android Studio o con:

```
./gradlew test
```
