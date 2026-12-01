package com.example.katEye.modulos.usuarios.usuario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.katEye.modulos.ubicacion.comuna.dto.ComunaResponse;
import com.example.katEye.modulos.ubicacion.comuna.service.ComunaService;
import com.example.katEye.modulos.ubicacion.region.dto.RegionResponse;
import com.example.katEye.modulos.ubicacion.region.service.RegionService;
import com.example.katEye.modulos.usuarios.rol.entity.RolEntidad;
import com.example.katEye.modulos.usuarios.rol.service.RolService;
import com.example.katEye.modulos.usuarios.usuario.dto.UsuarioResponse;
import com.example.katEye.modulos.usuarios.usuario.entity.Usuario;
import com.example.katEye.modulos.usuarios.usuario.repository.UsuarioRepository;
import com.example.katEye.shared.exception.ReglaNegocioException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

class UsuarioServiceTest {

    private UsuarioRepository usuarioRepository;
    private RolService rolService;
    private RegionService regionService;
    private ComunaService comunaService;
    private UsuarioService service;

    @BeforeEach
    void preparar() {
        usuarioRepository = mock(UsuarioRepository.class);
        rolService = mock(RolService.class);
        regionService = mock(RegionService.class);
        comunaService = mock(ComunaService.class);
        service = new UsuarioService(
                usuarioRepository,
                rolService,
                regionService,
                comunaService,
                mock(PasswordEncoder.class));

        when(regionService.obtener("13"))
                .thenReturn(new RegionResponse("13", "Metropolitana"));
        when(comunaService.obtener("13101"))
                .thenReturn(new ComunaResponse(
                        "13101", "Santiago", "13", "Metropolitana"));
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void noPermiteCambiarElRolPropio() {
        Usuario usuario = usuario("Administrador", true);
        RolEntidad vendedor = rol("Vendedor");
        autenticar(1L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(rolService.obtenerEntidad(2L)).thenReturn(vendedor);

        assertThrows(ReglaNegocioException.class, () -> service.asignarRol(1L, 2L));
    }

    @Test
    void noPermiteQuitarElRolAlUltimoAdministradorActivo() {
        Usuario usuario = usuario("Administrador", true);
        RolEntidad vendedor = rol("Vendedor");
        autenticar(99L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(rolService.obtenerEntidad(2L)).thenReturn(vendedor);
        when(usuarioRepository.contarActivosPorRol("Administrador")).thenReturn(1L);

        assertThrows(ReglaNegocioException.class, () -> service.asignarRol(1L, 2L));
    }

    @Test
    void permiteCambiarElRolSiHayOtroAdministradorActivo() {
        Usuario usuario = usuario("Administrador", true);
        RolEntidad vendedor = rol("Vendedor");
        autenticar(99L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(rolService.obtenerEntidad(2L)).thenReturn(vendedor);
        when(usuarioRepository.contarActivosPorRol("Administrador")).thenReturn(2L);

        UsuarioResponse respuesta = service.asignarRol(1L, 2L);

        assertEquals("Vendedor", respuesta.rol());
    }

    @Test
    void noPermiteDesactivarLaCuentaPropia() {
        Usuario usuario = usuario("Administrador", true);
        autenticar(1L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        assertThrows(ReglaNegocioException.class, () -> service.eliminar(1L));
    }

    @Test
    void noPermiteDesactivarAlUltimoAdministradorActivo() {
        Usuario usuario = usuario("Administrador", true);
        autenticar(99L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.contarActivosPorRol("Administrador")).thenReturn(1L);

        assertThrows(ReglaNegocioException.class, () -> service.eliminar(1L));
    }

    @Test
    void desactivaUnUsuarioSinBorrarlo() {
        Usuario usuario = usuario("Cliente", true);
        autenticar(99L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        service.eliminar(1L);

        assertFalse(usuario.isActivo());
    }

    private Usuario usuario(String nombreRol, boolean activo) {
        Usuario usuario = new Usuario(
                "Ana Pérez",
                "ana@example.com",
                "hash",
                "+56912345678",
                "13",
                "13101",
                rol(nombreRol));
        if (!activo) {
            usuario.desactivar();
        }
        return usuario;
    }

    private RolEntidad rol(String nombre) {
        RolEntidad rol = mock(RolEntidad.class);
        when(rol.getNombre()).thenReturn(nombre);
        return rol;
    }

    private void autenticar(Long id) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(id, null, List.of()));
    }
}
