package com.example.museodelosmuseos

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.museodelosmuseos.model.Rol
import com.example.museodelosmuseos.network.ArteApiService
import com.example.museodelosmuseos.network.ConfigDto
import com.example.museodelosmuseos.network.ObraDto
import com.example.museodelosmuseos.network.RespuestaObrasDto
import com.example.museodelosmuseos.repository.ObrasRepository
import com.example.museodelosmuseos.ui.components.BarraNavegacion
import com.example.museodelosmuseos.ui.components.LocalRol
import com.example.museodelosmuseos.ui.components.MensajeErrorRed
import com.example.museodelosmuseos.ui.navigation.Rutas
import com.example.museodelosmuseos.ui.screens.ObrasScreen
import com.example.museodelosmuseos.viewmodel.ObrasViewModel
import kotlinx.coroutines.awaitCancellation
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

// Pruebas instrumentadas de interfaz: se ejecutan en el emulador o en el celular.
// createComposeRule() dibuja cada @Composable con un ViewModel que usa una API simulada,
// y los componentes se buscan por su testTag (Modifier.testTag("...")) con onNodeWithTag.
@RunWith(AndroidJUnit4::class)
class ComposeUITest {

    @get:Rule
    val composeRule = createComposeRule()

    // Cómo se comporta la API simulada en cada prueba
    private enum class Modo { RESPONDE, FALLA, ESPERANDO }

    // API externa falsa: responde una obra, falla sin internet o se queda "esperando" al servidor
    private class ArteApiFalsa(private val modo: Modo) : ArteApiService {
        override suspend fun listarObras(campos: String, limite: Int): RespuestaObrasDto = when (modo) {
            Modo.RESPONDE -> RespuestaObrasDto(
                obras = listOf(ObraDto(1, "Water Lilies", "Claude Monet", "1906", null)),
                config = ConfigDto(null)
            )
            Modo.FALLA -> throw IOException("sin red")
            Modo.ESPERANDO -> awaitCancellation() // el servidor nunca responde
        }

        override suspend fun buscarObras(busqueda: String, campos: String, limite: Int) =
            listarObras(campos, limite)
    }

    private fun pantallaObras(modo: Modo) {
        val viewModel = ObrasViewModel(ObrasRepository(ArteApiFalsa(modo)))
        composeRule.setContent { ObrasScreen(viewModel = viewModel, onVolver = {}) }
    }

    // Espera (sin Thread.sleep) a que aparezca un componente con esa etiqueta
    private fun esperarEtiqueta(etiqueta: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag(etiqueta).fetchSemanticsNodes().isNotEmpty()
        }
    }

    // ---------- Pantalla de Obras (API externa) ----------

    @Test
    fun obrasScreen_mientrasCarga_muestraIndicadorCargando() {
        pantallaObras(Modo.ESPERANDO)

        composeRule.onNodeWithTag("cargando").assertIsDisplayed()
    }

    @Test
    fun obrasScreen_respuestaExitosa_dibujaLaListaYLaTarjeta() {
        pantallaObras(Modo.RESPONDE)

        esperarEtiqueta("obra_1")
        composeRule.onNodeWithTag("listaObras").assertIsDisplayed()
        composeRule.onNodeWithTag("obra_1").assertIsDisplayed()
        composeRule.onNodeWithText("Water Lilies").assertIsDisplayed()
    }

    @Test
    fun obrasScreen_sinInternet_muestraErrorYBotonReintentar() {
        pantallaObras(Modo.FALLA)

        esperarEtiqueta("error")
        composeRule.onNodeWithTag("error").assertIsDisplayed()
        composeRule.onNodeWithTag("botonReintentar").assertIsDisplayed()
    }

    // ---------- Tarjeta de error reutilizable ----------

    @Test
    fun mensajeErrorRed_seDibujaYReintentarResponde() {
        var reintentos = 0
        composeRule.setContent {
            MensajeErrorRed(mensaje = "Sin conexión con el servidor", onReintentar = { reintentos++ })
        }

        composeRule.onNodeWithTag("mensajeError").assertIsDisplayed()
        composeRule.onNodeWithTag("botonReintentar").performClick()

        assertEquals(1, reintentos)
    }

    // ---------- Barra de navegación según el rol ----------

    @Test
    fun barraNavegacion_clienteVeCatalogo() {
        composeRule.setContent {
            CompositionLocalProvider(LocalRol provides Rol.CLIENTE) {
                BarraNavegacion(rutaActual = Rutas.DASHBOARD, onNavegar = {})
            }
        }

        composeRule.onNodeWithTag("pestana_${Rutas.CATALOGO}").assertIsDisplayed()
        composeRule.onNodeWithTag("pestana_${Rutas.MAPA}").assertIsDisplayed()
    }

    @Test
    fun barraNavegacion_investigadorNoVeCatalogo() {
        composeRule.setContent {
            CompositionLocalProvider(LocalRol provides Rol.INVESTIGADOR) {
                BarraNavegacion(rutaActual = Rutas.DASHBOARD, onNavegar = {})
            }
        }

        composeRule.onNodeWithTag("pestana_${Rutas.MAPA}").assertIsDisplayed()
        composeRule.onNodeWithTag("pestana_${Rutas.CATALOGO}").assertDoesNotExist()
    }
}