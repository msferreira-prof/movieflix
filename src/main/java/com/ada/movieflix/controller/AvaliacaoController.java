package com.ada.movieflix.controller;

import com.ada.movieflix.entity.Avaliacao;
import com.ada.movieflix.repository.AvaliacaoRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/avaliacoes")
public class AvaliacaoController {
    
    private final AvaliacaoRepository avaliacaoRepo;
    public AvaliacaoController(AvaliacaoRepository avaliacaoRepo) {
        this.avaliacaoRepo = avaliacaoRepo;
    }

    @GetMapping
    public List<Avaliacao> listar() {
        return avaliacaoRepo.findAll();
    }
}
