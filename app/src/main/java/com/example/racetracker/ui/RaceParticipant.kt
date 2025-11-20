package com.example.racetracker.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

/**
 * Clase que representa a un participante en una carrera simulada.
 *
 * Cada participante tiene un nombre, un progreso máximo y valores relacionados con
 * la velocidad de incremento y el tiempo de espera entre cada actualización.
 * El progreso se usa para reflejar visualmente el avance en la interfaz de usuario.
 */
class RaceParticipant(
    val name: String,                       // Nombre del participante
    val maxProgress: Int = 100,             // Progreso total necesario para terminar la carrera
    val progressDelayMillis: Long = 500L,   // Tiempo en milisegundos entre cada incremento
    private val progressIncrement: Int = 1, // Cantidad que incrementa el progreso en cada ciclo
    private val initialProgress: Int = 0    // Progreso inicial al comenzar la carrera
) {

    init {
        // Validaciones que aseguran que los valores no sean inválidos
        require(maxProgress > 0) { "maxProgress=$maxProgress; must be > 0" }
        require(progressIncrement > 0) { "progressIncrement=$progressIncrement; must be > 0" }
    }

    // Variable observable utilizada por Jetpack Compose para actualizar la IU automáticamente.
    // 'mutableStateOf' permite que la IU se recomponga cuando cambia su valor.
    var currentProgress by mutableStateOf(initialProgress)
        private set // Solo esta clase puede modificar el valor

    /**
     * Función suspendida que simula el avance del participante en la carrera.
     *
     * Esta función debe ejecutarse dentro de una corrutina. Se encarga de incrementar el progreso
     * de manera gradual hasta completar el valor definido en `maxProgress`. Cada incremento ocurre
     * después de una pausa indicada por `progressDelayMillis`, simulando un avance real en el tiempo.
     *
     * `delay()` suspende la corrutina sin bloquear el hilo principal, lo que permite que
     * la interfaz de usuario continúe respondiendo mientras la animación sigue avanzando.
     *
     * Ejemplo de uso:
     * ```
     * viewModelScope.launch {
     *     participant.run()
     * }
     * ```
     */
    suspend fun run() {
        while (currentProgress < maxProgress) {
            delay(progressDelayMillis)   // Pausa sin bloquear el hilo (a diferencia de Thread.sleep)
            currentProgress += progressIncrement // Se incrementa el progreso en cada iteración
        }
    }

    /**
     * Reinicia el progreso del participante al valor inicial (0 o el definido).
     * Útil para comenzar una nueva carrera.
     */
    fun reset() {
        currentProgress = 0
    }
}

/**
 * Propiedad de extensión que devuelve el avance del participante como porcentaje
 * en formato de número decimal (entre 0.0 y 1.0), útil para barras de progreso.
 */
val RaceParticipant.progressFactor: Float
    get() = currentProgress / maxProgress.toFloat()
