package com.example.mindflow.ui.user

import android.util.Patterns
import androidx.compose.animation.core.copy
import androidx.compose.ui.semantics.password
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// No hay nada antes de la clase. Nos aseguramos de que no haya duplicados.
class UserViewModel : ViewModel() {

    // StateFlow privado y mutable para que solo el ViewModel pueda modificarlo.
    private val _uiState = MutableStateFlow(UserUIState())

    // StateFlow público e inmutable para que la UI (la pantalla) solo pueda observarlo.
    val uiState: StateFlow<UserUIState> = _uiState.asStateFlow()

    // --- Funciones para actualizar cada campo del formulario ---
    // La UI llamará a estas funciones cada vez que el usuario escriba algo.

    fun onNameChange(name: String) {
        // Usamos update para modificar el estado de forma segura.
        // .copy() crea una nueva instancia del estado con el campo 'name' actualizado.
        // También limpiamos el error del campo para que el mensaje desaparezca mientras el usuario corrige.
        _uiState.update { currentState ->
            currentState.copy(name = name, nameError = null)
        }
    }

    fun onEmailChange(email: String) {
        _uiState.update { currentState ->
            currentState.copy(email = email, emailError = null)
        }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { currentState ->
            currentState.copy(password = password, passwordError = null)
        }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update { currentState ->
            currentState.copy(confirmPassword = confirmPassword, confirmPasswordError = null)
        }
    }


    /**
     * Valida el formulario completo. Es llamada cuando el usuario presiona el botón de registro.
     * @return `true` si el formulario es válido, `false` si hay algún error.
     * Si hay errores, actualiza el `uiState` con los mensajes correspondientes para que la UI los muestre.
     */
    fun validateForm(): Boolean {
        val state = _uiState.value // Obtenemos el valor actual del estado para validarlo
        var isValid = true

        // Validar nombre: no puede estar vacío.
        val nameError = if (state.name.isBlank()) {
            isValid = false
            "El nombre no puede estar vacío."
        } else null

        // Validar email: no puede estar vacío y debe tener un formato válido.
        val emailError = if (state.email.isBlank()) {
            isValid = false
            "El correo no puede estar vacío."
        } else if (!Patterns.EMAIL_ADDRESS.matcher(state.email).matches()) {
            isValid = false
            "El formato del correo es inválido."
        } else null

        // Validar contraseña: debe tener al menos 6 caracteres.
        val passwordError = if (state.password.length < 6) {
            isValid = false
            "La contraseña debe tener al menos 6 caracteres."
        } else null

        // Validar confirmación de contraseña: debe ser igual a la contraseña.
        val confirmPasswordError = if (state.password != state.confirmPassword) {
            isValid = false
            "Las contraseñas no coinciden."
        } else null

        // Si alguna validación falló, actualizamos el estado con todos los errores encontrados.
        // La UI reaccionará a este cambio y mostrará los mensajes.
        if (!isValid) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError
                )
            }
        }

        return isValid
    }
}
