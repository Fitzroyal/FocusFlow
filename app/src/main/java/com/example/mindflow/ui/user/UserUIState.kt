package com.example.mindflow.ui.user

/**
 * Data class que representa el estado completo del formulario de registro.
 * Es inmutable, lo que significa que para cambiarlo, creamos una nueva instancia
 * con los datos actualizados usando la función .copy().
 */
data class UserUIState(
    // Datos ingresados por el usuario en el formulario
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",

    // Estado de los errores de validación para cada campo.
    // Usamos String? (nullable) para que si el valor es 'null', significa que no hay error.
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null
)
