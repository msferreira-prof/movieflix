package com.ada.movieflix.controller;

import com.ada.movieflix.entity.Filme;
import com.ada.movieflix.repository.FilmeRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/filmes")
@Tag(name = "Filmes", description = "Cadastro e consulta de filmes.")
public class FilmeController {

    private final FilmeRepository repo;

    public FilmeController(FilmeRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    @Operation(summary = "Listar filmes")
    public List<Filme> listar() {
        return repo.findAll();
    }

    @PostMapping
    @Operation(summary = "Criar filme")
    public Filme criar(@RequestBody Filme filme) {
        return repo.save(filme);
    }

    @GetMapping("/alive")
    @Operation(summary = "Verificar disponibilidade")
    public String getIsAlive() {
        return "Estou vivo!";
    }
    
}
