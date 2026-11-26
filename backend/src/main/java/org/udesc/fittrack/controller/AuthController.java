package org.udesc.fittrack.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.udesc.fittrack.dto.AuthDto.*;
import org.udesc.fittrack.service.AuthService;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<AuthResposta> cadastro(@Valid @RequestBody CadastroRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auth.cadastrar(r));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResposta> login(@Valid @RequestBody LoginRequest r) {
        return ResponseEntity.ok(auth.login(r));
    }
}
