package org.udesc.fittrack.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;
import org.udesc.fittrack.domain.Usuario;
import org.udesc.fittrack.dto.PainelDto.PainelResposta;
import org.udesc.fittrack.security.AutenticacaoFilter;
import org.udesc.fittrack.service.PainelService;

@RestController
public class PainelController {

    private final PainelService painel;

    public PainelController(PainelService painel) {
        this.painel = painel;
    }

    @GetMapping("/api/v1/painel")
    public ResponseEntity<PainelResposta> painel(@RequestAttribute(AutenticacaoFilter.USUARIO_LOGADO) Usuario logado) {
        return ResponseEntity.ok(painel.painel(logado));
    }
}
