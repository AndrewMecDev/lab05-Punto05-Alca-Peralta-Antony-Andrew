package com.example.cupcake

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.printToLog
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Pruebas instrumentadas de navegación para el flujo principal de la app Cupcake.
 *
 * Estas pruebas utilizan Jetpack Compose UI Testing para:
 * - Simular interacciones de usuario.
 * - Verificar que se navega a las pantallas esperadas.
 */
@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    /**
     * Flujo completo: Start → Flavor → Pickup → Summary.
     * Selecciona cantidad, sabor y fecha, y verifica que la pantalla de resumen aparece.
     */
    @Test
    fun completeFlow_navigatesThroughAllScreens() {
        val activity = composeRule.activity

        // Start: elegir cantidad (1 cupcake)
        composeRule.onNodeWithText(activity.getString(R.string.one_cupcake)).performClick()

        // Flavor: elegir un sabor (Vanilla) y Next
        composeRule.onNodeWithText(activity.getString(R.string.vanilla)).performClick()
        composeRule.onNodeWithText(activity.getString(R.string.next)).performClick()

        // Pickup: elegir la primera fecha (hoy) y Next
        val today = SimpleDateFormat("E MMM d", Locale.getDefault())
            .format(Calendar.getInstance().time)
        composeRule.onNodeWithText(today).performClick()
        composeRule.onNodeWithText(activity.getString(R.string.next)).performClick()

        // --- SOLUCIÓN: ESPERAR A QUE LA PANTALLA DE SUMMARY SE CARGUE ---
        // Espera a que el botón "Send" (o cualquier elemento único de Summary) exista y esté visible.
        composeRule.onRoot().printToLog("NAVIGATION_DEBUG")
        composeRule.waitUntil(5000L) { // Timeout de 5 segundos
            composeRule.onAllNodesWithText(activity.getString(R.string.send))
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Summary: verificar que el botón Enviar y el subtotal están visibles
        composeRule.onNodeWithText("Send Order to Another App").assertIsDisplayed()
        composeRule.onNodeWithText("Subtotal $5.00").assertExists()
    }

    /**
     * Cancelar desde Flavor debe volver a Start.
     */
    @Test
    fun cancelFromFlavor_returnsToStart() {
        val activity = composeRule.activity

        // Start → Flavor
        composeRule.onNodeWithText(activity.getString(R.string.six_cupcakes)).performClick()

        // Cancelar en Flavor
        composeRule.onNodeWithText(activity.getString(R.string.cancel)).performClick()

        // Verificar que de nuevo estamos en Start (existe botón de 6 cupcakes)
        composeRule.onNodeWithText(activity.getString(R.string.six_cupcakes)).assertIsDisplayed()
    }

    /**
     * El botón Atrás en la AppBar navega hacia arriba (Flavor → Start).
     */
    @Test
    fun topAppBar_backButton_navigatesUp() {
        val activity = composeRule.activity

        // Ir hasta Flavor
        composeRule.onNodeWithText(activity.getString(R.string.twelve_cupcakes)).performClick()

        // Pulsar el botón Atrás en la TopAppBar
        composeRule.onNodeWithContentDescription(activity.getString(R.string.back_button))
            .performClick()

        // Debe volver a Start (existe el botón de 12 cupcakes)
        composeRule.onNodeWithText(activity.getString(R.string.twelve_cupcakes)).assertIsDisplayed()
    }
}