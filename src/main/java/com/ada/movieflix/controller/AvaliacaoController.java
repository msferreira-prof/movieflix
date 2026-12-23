package com.ada.movieflix.controller;

import com.ada.movieflix.entity.Avaliacao;
import com.ada.movieflix.repository.AvaliacaoRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/avaliacoes")
@Tag(name = "Avaliações", description = "Consulta de avaliações cadastradas.")
public class AvaliacaoController {
    
    private final AvaliacaoRepository avaliacaoRepo;
    public AvaliacaoController(AvaliacaoRepository avaliacaoRepo) {
        this.avaliacaoRepo = avaliacaoRepo;
    }

    @GetMapping
    @Operation(summary = "Listar avaliações")
    public List<Avaliacao> listar() {
        return avaliacaoRepo.findAll();
    }
}
