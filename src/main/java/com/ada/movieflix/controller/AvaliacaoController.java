package com.ada.movieflix.controller;

import com.ada.movieflix.entity.Avaliacao;
import com.ada.movieflix.repository.AvaliacaoRepository;
import java.util.List;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/avaliacoes")
public class AvaliacaoController {
    
    private final AvaliacaoRepository avaliacaoRepo;
    public AvaliacaoController(AvaliacaoRepository avaliacaoRepo) {
        this.avaliacaoRepo = avaliacaoRepo;
    }

    public List<Avaliacao> listar() {
        return avaliacaoRepo.findAll();
    }
}
