package com.nordtafl.features.auth.domain.port.`in`

import com.nordtafl.features.user.domain.model.User

data class RegisterUserCommand(
    val nombre: String,
    val correo: String,
    val password: String,
    // DEPRECATED: ignorado por RegisterUserService. El rol de registro es siempre JUGADOR.
    // Se conserva por compatibilidad con tests; eliminar en fase 2 junto con su limpieza.
    val rol: String = "jugador",
    val aceptoTerminos: Boolean
)

interface RegisterUserUseCase {

    fun register(command: RegisterUserCommand): User
}