package com.bankdigital.bankdigital_api.controller;

import com.bankdigital.bankdigital_api.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/enviar-codigo")
    public ResponseEntity<Map<String, String>> enviarCodigo(@RequestBody Map<String, String> body) {
        String emailMascarado = authService.solicitarCodigo(body.get("numeroConta"));
        return ResponseEntity.ok(Map.of(
                "mensagem", "Código enviado para " + emailMascarado,
                "email", emailMascarado
        ));
    }

    @PostMapping("/validar-codigo")
    public ResponseEntity<Map<String, String>> validarCodigo(@RequestBody Map<String, String> body) {
        String token = authService.validarCodigo(body.get("numeroConta"), body.get("codigo"));
        return ResponseEntity.ok(Map.of(
                "token", token,
                "numeroConta", body.get("numeroConta")
        ));
    }
}
