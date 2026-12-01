package com.senasapp.usuariospringboot;

import com.senasapp.usuariospringboot.config.JwtConfig;
import com.senasapp.usuariospringboot.config.SeguridadConfig;
import com.senasapp.usuariospringboot.controller.PerfilController;
import com.senasapp.usuariospringboot.model.Usuario;
import com.senasapp.usuariospringboot.repository.UsuarioRepository;
import com.senasapp.usuariospringboot.service.JwtService;
import com.senasapp.usuariospringboot.service.PerfilService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PerfilController.class)
@Import({
        SeguridadConfig.class,
        JwtConfig.class,
        JwtService.class,
        PerfilService.class
})
class PerfilSeguridadTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository repositorio;

    @DynamicPropertySource
    static void configurarClave(DynamicPropertyRegistry registry) {
        byte[] clave = new byte[32];
        new SecureRandom().nextBytes(clave);
        String secreto = Base64.getEncoder().encodeToString(clave);
        registry.add("app.jwt.secret", () -> secreto);
    }

    @Test
    void solicitudSinTokenEsRechazada() throws Exception {
        mvc.perform(put("/api/perfil/1/foto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"foto\":\"\"}"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(repositorio);
    }

    @Test
    void tokenInvalidoEsRechazado() throws Exception {
        mvc.perform(put("/api/perfil/1/foto")
                        .header("Authorization", "Bearer invalido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"foto\":\"\"}"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(repositorio);
    }

    @Test
    void usuarioNoPuedeModificarOtraCuenta() throws Exception {
        String token = jwtService.generarToken(1);

        mvc.perform(put("/api/perfil/2/foto")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"foto\":\"\"}"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(repositorio);
    }

    @Test
    void usuarioPuedeModificarSuPropioPerfil() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setActivo(true);

        when(repositorio.findById(1))
                .thenReturn(Optional.of(usuario));

        when(repositorio.save(any(Usuario.class)))
                .thenReturn(usuario);

        String token = jwtService.generarToken(1);

        mvc.perform(put("/api/perfil/1/foto")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"foto\":\"\"}"))
                .andExpect(status().isOk());

        verify(repositorio).save(usuario);
    }

    @Test
    void usuarioDesactivadoNoPuedeModificarPerfil() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setActivo(false);

        when(repositorio.findById(1))
                .thenReturn(Optional.of(usuario));

        String token = jwtService.generarToken(1);

        mvc.perform(put("/api/perfil/1/foto")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"foto\":\"\"}"))
                .andExpect(status().isForbidden());

        verify(repositorio, never()).save(any(Usuario.class));
    }
}
