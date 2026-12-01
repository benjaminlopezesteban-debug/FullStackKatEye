package com.example.katEye.modulos.usuarios.auth.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import com.example.katEye.modulos.usuarios.usuario.dto.UsuarioResponse;

@Schema(description = "Token JWT y datos del usuario autenticado")
public record TokenResponse(
        String token,
        String tipo,
        long expiraEn,
        UsuarioResponse usuario) {
}
