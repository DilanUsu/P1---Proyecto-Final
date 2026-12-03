package com.example.aulaguia.pantallas

import com.example.aulaguia.ui.componentes.PasoGuia

internal object PasosGuia {
    val INICIO = listOf(
        PasoGuia(
            "inicio.perfil",
            "Bienvenido a la demo",
            "Este es un maestro de ejemplo. Toca tu foto o tu nombre para cambiar tus datos."
        ),
        PasoGuia(
            "inicio.calendario",
            "Tu calendario",
            "Los días con puntito tienen clase. Toca cualquier día para ver qué clases hay."
        ),
        PasoGuia(
            "inicio.clases",
            "Clases del día",
            "Cada tarjeta dice el grupo, la hora y el salón. Toca el salón para ver cómo llegar."
        ),
        PasoGuia(
            "inicio.vista",
            "Normal o compacto",
            "Si tienes muchas clases, cambia a compacto para ver una línea por clase."
        ),
        PasoGuia(
            "inicio.menu",
            "Menú de opciones",
            "Aquí están tus grupos, salones, avisos y respaldo. Toca Entendido y luego ábrelo para seguir."
        )
    )

    val MENU = listOf(
        PasoGuia(
            "menu.resumen",
            "Resumen del semestre",
            "Cuántos grupos, salones y notas tienes registrados."
        ),
        PasoGuia(
            "menu.grupos",
            "Mis grupos y salones",
            "Entra a ver tus clases y tus aulas, o registra nuevas con los botones de abajo."
        ),
        PasoGuia(
            "menu.avisos",
            "Avisos de clase",
            "Elige cuántos minutos antes quieres que te llegue un aviso con el salón."
        ),
        PasoGuia(
            "menu.calendario",
            "Calendario del teléfono",
            "Pasa todas tus clases al calendario de tu celular con un solo botón."
        ),
        PasoGuia(
            "menu.respaldo",
            "Respaldo",
            "Guarda tus datos en un archivo para no perderlos si cambias de teléfono."
        )
    )

    val GRUPOS = listOf(
        PasoGuia(
            "grupos.buscar",
            "Buscar",
            "Escribe una materia, un grupo o un salón y la lista se filtra al momento."
        ),
        PasoGuia(
            "grupos.tarjeta",
            "Un grupo",
            "Muestra su salón, días, horario y alumnos. Puedes editarlo o eliminarlo."
        ),
        PasoGuia(
            "grupos.agregar",
            "Agregar grupo",
            "Toca aquí para registrar una clase nueva."
        )
    )

    val NUEVO_GRUPO = listOf(
        PasoGuia(
            "nuevo.salon",
            "Elige el salón",
            "Escoge de la lista el aula donde das esta clase."
        ),
        PasoGuia(
            "nuevo.dias",
            "Días de clase",
            "Marca todos los días en que tienes esta clase."
        ),
        PasoGuia(
            "nuevo.horas",
            "Hora de inicio y fin",
            "Toca cada cuadro y elige la hora en el reloj."
        )
    )

    val SALONES = listOf(
        PasoGuia(
            "salones.tarjeta",
            "Un salón",
            "Dice el edificio, el piso y cómo llegar. Tócalo para ver sus notas."
        ),
        PasoGuia(
            "salones.qr",
            "Escanear QR",
            "Apunta la cámara al código pegado en una puerta y el salón se agrega solo."
        ),
        PasoGuia(
            "salones.agregar",
            "Agregar salón",
            "Registra un aula nueva con su ubicación y una foto."
        )
    )

    val DETALLE = listOf(
        PasoGuia(
            "detalle.info",
            "Datos del salón",
            "Edificio, piso, referencia para llegar, capacidad y equipo."
        ),
        PasoGuia(
            "detalle.nota",
            "Notas del salón",
            "Deja un consejo para el próximo maestro, por ejemplo dónde está el control del proyector."
        ),
        PasoGuia(
            "detalle.qr",
            "Código QR",
            "Imprímelo y pégalo en la puerta para que otros maestros agreguen este salón."
        ),
        PasoGuia(
            "detalle.editar",
            "Editar",
            "Cambia los datos del salón o tómale una foto."
        )
    )
}
