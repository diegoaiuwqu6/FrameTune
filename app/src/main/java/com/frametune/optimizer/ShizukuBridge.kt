package com.frametune.optimizer

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader
import java.lang.reflect.Method

data class ShellResult(
    val exitCode: Int,
    val stdout: String,
    val stderr: String,
    val success: Boolean
)

object ShizukuBridge {
    const val REQUEST_CODE = 7101

    fun isServiceActive(): Boolean = try {
        Shizuku.pingBinder()
    } catch (_: Throwable) {
        false
    }

    fun hasPermission(): Boolean = try {
        Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED
    } catch (_: Throwable) {
        false
    }

    fun requestPermission() {
        try {
            if (isServiceActive() && !hasPermission()) {
                Shizuku.requestPermission(REQUEST_CODE)
            }
        } catch (_: Throwable) {
            // El estado se vuelve a consultar desde la pantalla.
        }
    }

    suspend fun execute(command: String): ShellResult = withContext(Dispatchers.IO) {
        if (!isServiceActive()) {
            return@withContext ShellResult(-1, "", "Shizuku no está conectado.", false)
        }
        if (!hasPermission()) {
            return@withContext ShellResult(-1, "", "Falta el permiso de Shizuku.", false)
        }
        try {
            val method: Method = Shizuku::class.java.getMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            val process = method.invoke(null, arrayOf("sh", "-c", command), null, null) as Process
            val stdout = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
            val stderr = BufferedReader(InputStreamReader(process.errorStream)).use { it.readText() }
            val code = process.waitFor()
            ShellResult(code, stdout.trim(), stderr.trim(), code == 0)
        } catch (e: Throwable) {
            ShellResult(-1, "", e.cause?.message ?: e.message ?: "Error al ejecutar el comando.", false)
        }
    }

    fun status(context: Context): String = when {
        !isServiceActive() -> "Shizuku no está activo. Abre Shizuku y conecta el servicio."
        !hasPermission() -> "Shizuku está activo, pero falta conceder el permiso."
        else -> "Shizuku conectado y autorizado."
    }
}
