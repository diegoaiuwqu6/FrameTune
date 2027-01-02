package com.frametune.optimizer

data class Tweak(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val commandOn: String,
    val commandOff: String
)

object TweaksCatalog {
    val categories = listOf(
        "Gráficos y juegos",
        "CPU, RAM y sistema",
        "Red",
        "Temperatura"
    )

    val items = listOf(
        Tweak("speed_profile", "Precompilar juegos", "Optimiza archivos de la app seleccionada. Puede tardar.", "Gráficos y juegos",
            "cmd package compile -m speed-profile -a", "cmd package compile --reset -a"),
        Tweak("low_power", "Desactivar ahorro de energía", "Solicita desactivar el modo de ahorro del sistema.", "CPU, RAM y sistema",
            "settings put global low_power 0", "settings put global low_power 1"),
        Tweak("anim_half", "Animaciones a 0.5×", "Reduce la duración de las animaciones del sistema.", "CPU, RAM y sistema",
            "settings put global window_animation_scale 0.5; settings put global transition_animation_scale 0.5; settings put global animator_duration_scale 0.5",
            "settings put global window_animation_scale 1; settings put global transition_animation_scale 1; settings put global animator_duration_scale 1"),
        Tweak("wifi_scan", "Limitar búsqueda Wi-Fi en segundo plano", "Puede reducir actividad de búsqueda; puede afectar la ubicación.", "Red",
            "settings put global wifi_scan_always_enabled 0", "settings put global wifi_scan_always_enabled 1"),
        Tweak("ble_scan", "Limitar búsqueda Bluetooth", "Puede afectar funciones de ubicación y dispositivos cercanos.", "Red",
            "settings put global ble_scan_always_enabled 0", "settings put global ble_scan_always_enabled 1"),
        Tweak("mobile_data", "Datos móviles siempre activos", "Desactiva la conexión móvil permanente cuando se usa Wi-Fi.", "Red",
            "settings put global mobile_data_always_on 0", "settings put global mobile_data_always_on 1"),
        Tweak("trim", "Limpiar cachés del sistema", "Android decide qué cachés puede liberar; no aumenta FPS garantizados.", "Temperatura",
            "pm trim-caches 512M", "echo 'No requiere restauración'")
    )

    val myths = listOf(
        "Forzar 4× MSAA: puede aumentar la carga gráfica y el calor.",
        "Limpiadores agresivos de RAM: pueden cerrar apps y empeorar la fluidez.",
        "Borrar caché de sombreadores constantemente: puede causar tirones al volver a jugar.",
        "Bajar la resolución global por debajo del 50%: puede dificultar el uso y no garantiza más FPS."
    )

    // Los cambios sensibles o dependientes del fabricante no se ejecutan automáticamente.
    val safetyNotes = listOf(
        "No se desactiva Joyose ni ningún servicio de control térmico.",
        "No se fuerza el modo de rendimiento fijo de la CPU.",
        "No se hace overclock de CPU/GPU: requiere soporte específico del kernel y no es seguro ni universal.",
        "No se limita la cantidad de procesos en segundo plano.",
        "Los valores de fábrica exactos pueden variar según el fabricante."
    )
}
