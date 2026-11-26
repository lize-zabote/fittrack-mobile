package org.udesc.fittrack.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.udesc.fittrack.domain.StatusTreino;
import org.udesc.fittrack.domain.Usuario;
import org.udesc.fittrack.dto.TreinoDto.*;
import org.udesc.fittrack.security.AutenticacaoFilter;
import org.udesc.fittrack.service.TreinoService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/treinos")
public class TreinoController {

    private final TreinoService treinos;

    public TreinoController(TreinoService treinos) {
        this.treinos = treinos;
    }

    @GetMapping
    public ResponseEntity<List<TreinoResumo>> listar(@RequestAttribute(AutenticacaoFilter.USUARIO_LOGADO) Usuario logado,
                                                     @RequestParam(required = false) StatusTreino status) {
        return ResponseEntity.ok(treinos.listar(logado, status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TreinoResposta> buscar(@RequestAttribute(AutenticacaoFilter.USUARIO_LOGADO) Usuario logado,
                                                 @PathVariable Integer id) {
        return ResponseEntity.ok(treinos.buscar(logado, id));
    }

    @PostMapping
    public ResponseEntity<TreinoResposta> criar(@RequestAttribute(AutenticacaoFilter.USUARIO_LOGADO) Usuario logado,
                                                @Valid @RequestBody TreinoRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(treinos.criar(logado, r));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TreinoResposta> atualizar(@RequestAttribute(AutenticacaoFilter.USUARIO_LOGADO) Usuario logado,
                                                    @PathVariable Integer id, @Valid @RequestBody TreinoRequest r) {
        return ResponseEntity.ok(treinos.atualizar(logado, id, r));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@RequestAttribute(AutenticacaoFilter.USUARIO_LOGADO) Usuario logado,
                                        @PathVariable Integer id) {
        treinos.excluir(logado, id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/situacao")
    public ResponseEntity<TreinoResposta> situacao(@RequestAttribute(AutenticacaoFilter.USUARIO_LOGADO) Usuario logado,
                                                   @PathVariable Integer id, @Valid @RequestBody SituacaoRequest r) {
        return ResponseEntity.ok(treinos.alterarSituacao(logado, id, r));
    }
}
