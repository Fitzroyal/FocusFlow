package com.example.mindflow

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

/**
 * Rutas de navegación de la aplicación
 */
object Routes {
    const val SIMULATION_START = "simulation_start"
    const val SIGN_UP = "signup"
    const val REGISTRATION_SUCCESS = "registration_success"
    const val BLANK_SCREEN = "blank_screen"
}

/**
 * Componente principal que gestiona la navegación entre pantallas.
 */
@Composable
fun AppNavigator() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.SIMULATION_START
    ) {
        composable(Routes.SIMULATION_START) {
            SimulationStartScreen(
                onNavigateToSignUp = { navController.navigate(Routes.SIGN_UP) }
            )
        }

        composable(Routes.SIGN_UP) {
            // Se asume que SignUpScreen.kt existe y contiene la pantalla de registro
            SignUpScreen(
                onNavigateToSuccess = {
                    navController.navigate(Routes.REGISTRATION_SUCCESS)
                }
            )
        }

        composable(Routes.REGISTRATION_SUCCESS) {
            RegistrationSuccessScreen(
                onNavigateToBlankScreen = {
                    navController.navigate(Routes.BLANK_SCREEN) {
                        popUpTo(Routes.SIMULATION_START) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.BLANK_SCREEN) {
            BlankScreen() // Ahora usa Scaffold y ModalNavigationDrawer
        }
    }
}

// ------------------------------------------------------------------
// PANTALLAS DE SOPORTE
// ------------------------------------------------------------------

@Composable
fun SimulationStartScreen(onNavigateToSignUp: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Bienvenido a MindFlow", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(48.dp))
        Button(onClick = onNavigateToSignUp, modifier = Modifier.fillMaxWidth()) {
            Text("Empezar Registro (Paso 1 de 3)")
        }
    }
}

@Composable
fun RegistrationSuccessScreen(onNavigateToBlankScreen: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "✅ ¡Registro Exitoso!", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onTertiaryContainer)
        Spacer(modifier = Modifier.height(48.dp))
        Button(onClick = onNavigateToBlankScreen, modifier = Modifier.fillMaxWidth()) {
            Text("Continuar a la Aplicación")
        }
    }
}

/**
 * Pantalla Principal de la Aplicación (Futuro Temporizador Pomodoro)
 * Utiliza Scaffold y ModalNavigationDrawer para la estructura de la aplicación.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlankScreen() {
    // 1. Manejo del estado del cajón de navegación
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    ModalNavigationDrawer(
        drawerState = drawerState,
        // 2. Contenido del Cajón (la barra que se despliega)
        drawerContent = {
            ModalDrawerSheet(
                // Opcional: limitar el ancho del drawer para que se vea mejor
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Menú MindFlow",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Divider(Modifier.padding(horizontal = 16.dp, vertical = 8.dp))

                // Elemento 1 del menú
                NavigationDrawerItem(
                    label = { Text("Temporizador Pomodoro") },
                    selected = true,
                    onClick = { scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                // Elemento 2 del menú
                NavigationDrawerItem(
                    label = { Text("Configuración de Cuentas") },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        },
        // Permite abrir y cerrar el cajón con un gesto de deslizamiento
        gesturesEnabled = drawerState.isOpen
    ) {
        // 3. La estructura principal de la pantalla
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("MindFlow App") },
                    // Icono para abrir el cajón manualmente
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch {
                                drawerState.open() // Abre el cajón al hacer clic en el ícono
                            }
                        }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Abrir menú")
                        }
                    }
                )
            },
            // Contenido principal de la pantalla
            content = { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(padding) // IMPORTANTE: Aplica el padding del TopBar
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Área de Aplicación Funcional (Pomodoro)",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Presiona el ícono de menú (tres líneas) arriba a la izquierda para ver el cajón que se despliega.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth(0.8f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
        )
    }
}
