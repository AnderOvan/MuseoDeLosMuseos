package com.example.museodelosmuseos.repository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

// Reintentos cuando falla la red: 1 intento normal + 2 reintentos = 3 en total
private const val REINTENTOS = 2
private const val ESPERA_ENTRE_INTENTOS_MS = 1_000L

// Ejecuta una llamada a la red y devuelve Result:
//  - Result.success(dato) si el servidor respondió bien
//  - Result.failure(error) si no hay conexión, el servidor falló o el JSON no calza
// Si falla la red (IOException) se reintenta 2 veces, esperando 1 segundo entre intentos.
// Un error HTTP (404, 500...) no se reintenta: el servidor ya respondió y daría lo mismo.
// Así el ViewModel decide qué mostrar sin que la app se cierre.
suspend fun <T> llamadaSegura(bloque: suspend () -> T): Result<T> {
    var ultimoError: Throwable? = null
    repeat(REINTENTOS + 1) { intento ->
        try {
            return Result.success(bloque())
        } catch (e: CancellationException) {
            throw e // la pantalla se cerró: no es un error, se deja pasar
        } catch (e: IOException) {
            ultimoError = e // falla de red: puede ser momentánea, se vuelve a intentar
            if (intento < REINTENTOS) delay(ESPERA_ENTRE_INTENTOS_MS)
        } catch (e: Exception) {
            return Result.failure(e) // error HTTP o JSON: no se reintenta
        }
    }
    return Result.failure(ultimoError ?: IOException("Sin conexión"))
}

// Los DELETE no devuelven cuerpo: si el código no es 2xx se lanza el error HTTP
fun Response<Unit>.exigirExito() {
    if (!isSuccessful) throw HttpException(this)
}