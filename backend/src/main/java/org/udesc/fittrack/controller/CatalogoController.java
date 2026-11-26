package org.udesc.fittrack.controller;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.udesc.fittrack.dto.CatalogoDto.ExercicioResposta;
import org.udesc.fittrack.dto.CatalogoDto.ModalidadeResposta;
import org.udesc.fittrack.service.CatalogoService;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/api/v1/modalidades")
public class CatalogoController {

    private static final CacheControl CACHE = CacheControl.maxAge(Duration.ofDays(1)).cachePrivate();

    private final CatalogoService catalogo;

    public CatalogoController(CatalogoService catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping
    public ResponseEntity<List<ModalidadeResposta>> modalidades() {
        return ResponseEntity.ok().cacheControl(CACHE).body(catalogo.modalidades());
    }

    @GetMapping("/{id}/exercicios")
    public ResponseEntity<List<ExercicioResposta>> exercicios(@PathVariable Integer id) {
        return ResponseEntity.ok().cacheControl(CACHE).body(catalogo.exercicios(id));
    }
}
