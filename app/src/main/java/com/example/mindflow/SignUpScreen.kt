package com.example.mindflow

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
// Estas son las importaciones clave que conectan todo
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindflow.ui.user.UserViewModel
import com.example.mindflow.ui.theme.MindFlowTheme // Asegúrate de que el nombre de tu tema sea el correcto

@Composable
fun SignUpScreen(
    onNavigateToSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    // 1. Inyectamos el ViewModel usando la función de la librería que acabas de añadir.
    userViewModel: UserViewModel = viewModel()
) {
    val focusManager = LocalFocusManager.current

    // 2. Observamos el estado (uiState) del ViewModel.
    // 'collectAsState()' convierte el StateFlow del VM en un State de Compose.
    // Cada vez que el estado cambie en el VM, la pantalla se "redibujará" con los nuevos datos.
    val uiState by userViewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Crear Cuenta MindFlow",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Ingresa tus datos para empezar a usar Pomodoro.",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // --- Campo de Nombre ---
        OutlinedTextField(
            value = uiState.name, // 3. El valor ahora viene directamente del ViewModel
            onValueChange = userViewModel::onNameChange, // 4. Notificamos al ViewModel del cambio
            label = { Text("Nombre Completo") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Nombre") },
            isError = uiState.nameError != null, // 5. El estado de error también viene del ViewModel
            supportingText = {
                val error = uiState.nameError
                if (error != null) {
                    Text(error)
                }
            },
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))

        // --- Campo de Email ---
        OutlinedTextField(
            value = uiState.email,
            onValueChange = userViewModel::onEmailChange,
            label = { Text("Correo Electrónico") },
            isError = uiState.emailError != null,
            supportingText = {
                val error = uiState.emailError
                if (error != null) {
                    Text(error)
                }
            },
            leadingIcon = { Icon(Icons.Default.MailOutline, contentDescription = "Email") },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))

        // --- Campo de Contraseña ---
        OutlinedTextField(
            value = uiState.password,
            onValueChange = userViewModel::onPasswordChange,
            label = { Text("Contraseña") },
            isError = uiState.passwordError != null,
            supportingText = {
                val error = uiState.passwordError
                if (error != null) {
                    Text(error)
                }
            },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))

        // --- Campo de Confirmar Contraseña ---
        OutlinedTextField(
            value = uiState.confirmPassword,
            onValueChange = userViewModel::onConfirmPasswordChange,
            label = { Text("Confirmar Contraseña") },
            isError = uiState.confirmPasswordError != null,
            supportingText = {
                val error = uiState.confirmPasswordError
                if (error != null) {
                    Text(error)
                }
            },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Confirmar Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))

        // --- Botón de Registro ---
        Button(
            onClick = {
                // 6. Al hacer clic, le pedimos al ViewModel que valide el formulario.
                if (userViewModel.validateForm()) {
                    // Si el ViewModel dice que todo es válido, entonces navegamos.
                    onNavigateToSuccess()
                }
                // Si no es válido, el ViewModel ya actualizó el `uiState` con los errores,
                // y la pantalla se redibujará automáticamente para mostrarlos. No hay que hacer nada más.
            },
            // El botón se activa solo si los campos de texto tienen algo de contenido.
            enabled = uiState.name.isNotBlank() && uiState.email.isNotBlank() &&
                    uiState.password.isNotBlank() && uiState.confirmPassword.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Registrarse", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SignUpScreenPreview() {
    // Es una buena práctica envolver el Preview con tu tema para que se vea como la app real.
    MindFlowTheme {
        SignUpScreen(onNavigateToSuccess = {})
    }
}
