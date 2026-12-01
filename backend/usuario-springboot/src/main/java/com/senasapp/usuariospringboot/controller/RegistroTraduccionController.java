package com.senasapp.usuariospringboot.controller;

import com.senasapp.usuariospringboot.model.RegistroTraduccion;
import com.senasapp.usuariospringboot.repository.RegistroTraduccionRepository;
import com.senasapp.usuariospringboot.repository.SenaRepository;
import com.senasapp.usuariospringboot.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin(origins = {
        "http://localhost:5173",
        "${WEB_USUARIO_URL:http://localhost:5173}"
})
@RestController
@RequestMapping("/api/traducciones")
public class RegistroTraduccionController {

    private final RegistroTraduccionRepository registroRepository;
    private final SenaRepository senaRepository;
    private final UsuarioRepository usuarioRepository;

    public RegistroTraduccionController(
            RegistroTraduccionRepository registroRepository,
            SenaRepository senaRepository,
            UsuarioRepository usuarioRepository) {
        this.registroRepository = registroRepository;
        this.senaRepository = senaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Anota una palabra traducida (para las estadísticas del admin)
    @PostMapping
    public ResponseEntity<?> registrar(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal Jwt jwt) {

        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Usuario no autenticado"));
        }

        Integer idUsuario;

        try {
            idUsuario = Integer.valueOf(jwt.getSubject());
        } catch (NumberFormatException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Token no válido"));
        }

        if (usuarioRepository.findById(idUsuario)
                .filter(usuario -> usuario.isActivo()).isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Cuenta no disponible"));
        }

        String nombre = body.get("sena");
        nombre = nombre == null ? "" : nombre.trim();

        if (nombre.isEmpty() || nombre.length() > 100) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Nombre de seña no válido"));
        }

        RegistroTraduccion registro = new RegistroTraduccion();
        registro.setNombreSena(nombre);
        registro.setIdUsuario(idUsuario);

        senaRepository.findFirstByNombreIgnoreCase(nombre)
                .ifPresent(s -> registro.setIdSena(s.getIdSena()));

        registroRepository.save(registro);

        return ResponseEntity.ok(Map.of("status", "registrado"));
    }
}