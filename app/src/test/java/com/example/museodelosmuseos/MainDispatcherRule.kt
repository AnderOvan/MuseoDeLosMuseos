package com.example.museodelosmuseos

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

// Los ViewModels lanzan corrutinas en Dispatchers.Main (el hilo de la pantalla),
// que no existe en una prueba unitaria. Esta regla lo reemplaza con Dispatchers.setMain
// por un StandardTestDispatcher antes de cada test y lo restaura al terminar.
// Con StandardTestDispatcher las corrutinas quedan en cola: el test decide cuándo
// avanzan con advanceUntilIdle() (así se controla la "latencia" sin Thread.sleep).
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}