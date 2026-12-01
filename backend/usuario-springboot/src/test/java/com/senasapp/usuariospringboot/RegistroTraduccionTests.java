package com.senasapp.usuariospringboot;

import com.senasapp.usuariospringboot.config.JwtConfig;
import com.senasapp.usuariospringboot.config.SeguridadConfig;
import com.senasapp.usuariospringboot.controller.RegistroTraduccionController;
import com.senasapp.usuariospringboot.model.RegistroTraduccion;
import com.senasapp.usuariospringboot.model.Sena;
import com.senasapp.usuariospringboot.model.Usuario;
import com.senasapp.usuariospringboot.repository.RegistroTraduccionRepository;
import com.senasapp.usuariospringboot.repository.SenaRepository;
import com.senasapp.usuariospringboot.repository.UsuarioRepository;
import com.senasapp.usuariospringboot.service.JwtService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RegistroTraduccionController.class)
@Import({
        SeguridadConfig.class,
        JwtConfig.class,
        JwtService.class
})
class RegistroTraduccionTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private RegistroTraduccionRepository registroRepository;

    @MockitoBean
    private SenaRepository senaRepository;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @DynamicPropertySource
    static void configurarClave(DynamicPropertyRegistry registry) {
        byte[] clave = new byte[32];
        new SecureRandom().nextBytes(clave);
        String secreto = Base64.getEncoder().encodeToString(clave);
        registry.add("app.jwt.secret", () -> secreto);
    }

    @Test
    void solicitudSinTokenEsRechazada() throws Exception {
        mvc.perform(post("/api/traducciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sena\":\"Hola\"}"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(registroRepository);
    }

    @Test
    void tokenInvalidoEsRechazado() throws Exception {
        mvc.perform(post("/api/traducciones")
                        .header("Authorization", "Bearer invalido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sena\":\"Hola\"}"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(registroRepository);
    }

    @Test
    void traduccionSeAsociaAlUsuarioAutenticado() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setActivo(true);

        Sena sena = mock(Sena.class);
        when(sena.getIdSena()).thenReturn(1);

        when(usuarioRepository.findById(3))
                .thenReturn(Optional.of(usuario));

        when(senaRepository.findFirstByNombreIgnoreCase("Hola"))
                .thenReturn(Optional.of(sena));

        String token = jwtService.generarToken(3);

        mvc.perform(post("/api/traducciones")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sena\":\"Hola\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<RegistroTraduccion> captor =
                ArgumentCaptor.forClass(RegistroTraduccion.class);

        verify(registroRepository).save(captor.capture());

        RegistroTraduccion registro = captor.getValue();

        assertEquals(Integer.valueOf(3), registro.getIdUsuario());
        assertEquals(Integer.valueOf(1), registro.getIdSena());
        assertEquals("Hola", registro.getNombreSena());
    }

    @Test
    void ignoraIdentificadorEnviadoPorElCliente() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setActivo(true);

        when(usuarioRepository.findById(3))
                .thenReturn(Optional.of(usuario));

        when(senaRepository.findFirstByNombreIgnoreCase("Hola"))
                .thenReturn(Optional.empty());

        String token = jwtService.generarToken(3);

        mvc.perform(post("/api/traducciones")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sena\":\"Hola\",\"id_usuario\":\"99\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<RegistroTraduccion> captor =
                ArgumentCaptor.forClass(RegistroTraduccion.class);

        verify(registroRepository).save(captor.capture());

        assertEquals(Integer.valueOf(3),
                captor.getValue().getIdUsuario());
    }

    @Test
    void usuarioDesactivadoNoPuedeRegistrarTraducciones() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setActivo(false);

        when(usuarioRepository.findById(3))
                .thenReturn(Optional.of(usuario));

        String token = jwtService.generarToken(3);

        mvc.perform(post("/api/traducciones")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sena\":\"Hola\"}"))
                .andExpect(status().isForbidden());

        verify(registroRepository, never())
                .save(any(RegistroTraduccion.class));
    }

    @Test
    void usuarioInexistenteNoPuedeRegistrarTraducciones() throws Exception {
        when(usuarioRepository.findById(99))
                .thenReturn(Optional.empty());

        String token = jwtService.generarToken(99);

        mvc.perform(post("/api/traducciones")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sena\":\"Hola\"}"))
                .andExpect(status().isForbidden());

        verify(registroRepository, never())
                .save(any(RegistroTraduccion.class));
    }

    @Test
    void nombreDeSenaVacioEsRechazado() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setActivo(true);

        when(usuarioRepository.findById(3))
                .thenReturn(Optional.of(usuario));

        String token = jwtService.generarToken(3);

        mvc.perform(post("/api/traducciones")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sena\":\"\"}"))
                .andExpect(status().isBadRequest());

        verify(registroRepository, never())
                .save(any(RegistroTraduccion.class));
    }
}
