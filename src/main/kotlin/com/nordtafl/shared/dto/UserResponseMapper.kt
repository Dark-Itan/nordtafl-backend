package com.nordtafl.shared.dto

import com.nordtafl.features.user.domain.model.User

fun User.toResponse(): UserResponse {
    return UserResponse(
        id = this.id.toString(),
        nombre = this.nombre,
        correo = this.correo.value,
        rol = this.rol.name.lowercase(),
        estado = this.estado.name.lowercase(),
        emailVerificado = this.emailVerificado,
        avatarUrl = this.avatarUrl,
        ultimoAcceso = this.ultimoAcceso,
        creadoEn = this.createdAt
    )
}