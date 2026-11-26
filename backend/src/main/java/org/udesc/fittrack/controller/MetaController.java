package org.udesc.fittrack.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.udesc.fittrack.domain.StatusMeta;
import org.udesc.fittrack.domain.Usuario;
import org.udesc.fittrack.dto.MetaDto.*;
import org.udesc.fittrack.security.AutenticacaoFilter;
import org.udesc.fittrack.service.MetaService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/metas")
public class MetaController {

    private final MetaService metas;

    public MetaController(MetaService metas) {
        this.metas = metas;
    }

    @GetMapping
    public ResponseEntity<List<MetaResposta>> listar(@RequestAttribute(AutenticacaoFilter.USUARIO_LOGADO) Usuario logado,
                                                     @RequestParam(required = false) StatusMeta status) {
        return ResponseEntity.ok(metas.listar(logado, status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MetaResposta> buscar(@RequestAttribute(AutenticacaoFilter.USUARIO_LOGADO) Usuario logado,
                                               @PathVariable Integer id) {
        return ResponseEntity.ok(metas.buscar(logado, id));
    }

    @PostMapping
    public ResponseEntity<MetaResposta> criar(@RequestAttribute(AutenticacaoFilter.USUARIO_LOGADO) Usuario logado,
                                              @Valid @RequestBody MetaRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(metas.criar(logado, r));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MetaResposta> atualizar(@RequestAttribute(AutenticacaoFilter.USUARIO_LOGADO) Usuario logado,
                                                  @PathVariable Integer id, @Valid @RequestBody MetaRequest r) {
        return ResponseEntity.ok(metas.atualizar(logado, id, r));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@RequestAttribute(AutenticacaoFilter.USUARIO_LOGADO) Usuario logado,
                                        @PathVariable Integer id) {
        metas.excluir(logado, id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/situacao")
    public ResponseEntity<MetaResposta> situacao(@RequestAttribute(AutenticacaoFilter.USUARIO_LOGADO) Usuario logado,
                                                 @PathVariable Integer id, @Valid @RequestBody SituacaoRequest r) {
        return ResponseEntity.ok(metas.alterarSituacao(logado, id, r));
    }

    @GetMapping("/{id}/progresso")
    public ResponseEntity<List<ProgressoItem>> historico(@RequestAttribute(AutenticacaoFilter.USUARIO_LOGADO) Usuario logado,
                                                         @PathVariable Integer id) {
        return ResponseEntity.ok(metas.historico(logado, id));
    }

    @PostMapping("/{id}/progresso")
    public ResponseEntity<ProgressoResposta> registrarProgresso(@RequestAttribute(AutenticacaoFilter.USUARIO_LOGADO) Usuario logado,
                                                                @PathVariable Integer id, @Valid @RequestBody ProgressoRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(metas.registrarProgresso(logado, id, r));
    }
}
