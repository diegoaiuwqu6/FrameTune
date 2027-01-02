# FrameTune

Proyecto Android nativo Kotlin + Jetpack Compose (Material 3), package `com.frametune.optimizer`.

## Compilar
Abre el proyecto en Android Studio con JDK 17 y Android SDK 35, o ejecuta:
`gradle assembleDebug`

El workflow de GitHub Actions compila el APK y lo publica como artefacto.

## Uso de Shizuku
1. Instala y abre Shizuku desde su fuente oficial.
2. Inicia el servicio siguiendo las instrucciones de Shizuku para tu dispositivo.
3. Abre FrameTune y concede el permiso solicitado.
4. Comprueba el resultado de cada acción en la tarjeta de estado.

## Límites y seguridad
- FPS y temperatura se muestran como estimaciones; no se leen métricas reales de otro juego.
- No se desactiva Joyose ni ningún mecanismo térmico, no se fuerza la CPU y no se limita agresivamente la RAM.
- El perfil de juego seguro guarda los valores actuales de ahorro de batería y animaciones para restaurarlos; solo cambia esos ajustes del sistema.
- FrameTune no hace overclock de CPU/GPU. Las frecuencias dependen del kernel y del fabricante, y forzarlas puede causar inestabilidad o sobrecalentamiento.
- Las recomendaciones se basan en información general del dispositivo; no miden FPS reales ni garantizan mejoras.
- Algunos comandos dependen de la versión de Android y del fabricante, y pueden ser ignorados.
- La restauración devuelve ajustes conocidos a valores comunes, pero no puede reconstruir valores personalizados previos que no se hayan guardado.
- La opción ANGLE / Game Mode depende del soporte del dispositivo; los comandos pueden fallar sin cerrar la app.
