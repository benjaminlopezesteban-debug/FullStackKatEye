package com.example.katEye.shared.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.katEye.modulos.usuarios.rol.entity.RolEntidad;
import com.example.katEye.modulos.usuarios.usuario.entity.Usuario;
import com.example.katEye.modulos.usuarios.usuario.repository.UsuarioRepository;
import io.jsonwebtoken.Claims;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

class JwtAuthFilterTest {

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void rechazaUsuariosInactivosAunqueElTokenSeaValido() throws Exception {
        JwtService jwtService = mock(JwtService.class);
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        Claims claims = mock(Claims.class);
        Usuario usuario = usuario("Vendedor", false);

        when(claims.getSubject()).thenReturn("1");
        when(jwtService.parsear("token")).thenReturn(claims);
        when(usuarioRepository.findByIdConRol(1L)).thenReturn(Optional.of(usuario));

        JwtAuthFilter filtro = new JwtAuthFilter(jwtService, usuarioRepository);
        filtro.doFilter(peticion(), new MockHttpServletResponse(), new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void usaElRolActualDeLaBaseYNoElDelToken() throws Exception {
        JwtService jwtService = mock(JwtService.class);
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        Claims claims = mock(Claims.class);
        Usuario usuario = usuario("Vendedor", true);

        when(claims.getSubject()).thenReturn("1");
        when(claims.get("rol", String.class)).thenReturn("CLIENTE");
        when(jwtService.parsear("token")).thenReturn(claims);
        when(usuarioRepository.findByIdConRol(1L)).thenReturn(Optional.of(usuario));

        JwtAuthFilter filtro = new JwtAuthFilter(jwtService, usuarioRepository);
        filtro.doFilter(peticion(), new MockHttpServletResponse(), new MockFilterChain());

        assertEquals(
                "ROLE_VENDEDOR",
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getAuthorities()
                        .iterator()
                        .next()
                        .getAuthority());
    }

    private MockHttpServletRequest peticion() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token");
        return request;
    }

    private Usuario usuario(String nombreRol, boolean activo) {
        RolEntidad rol = mock(RolEntidad.class);
        when(rol.getNombre()).thenReturn(nombreRol);
        Usuario usuario = new Usuario(
                "Ana Pérez",
                "ana@example.com",
                "hash",
                "+56912345678",
                "13",
                "13101",
                rol);
        if (!activo) {
            usuario.desactivar();
        }
        return usuario;
    }
}
