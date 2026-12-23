package com.ada.movieflix.controller;

import com.ada.movieflix.dto.AvaliacaoPorFilmeAnaliticaDto;
import com.ada.movieflix.dto.AvaliacaoPorFilmeDto;
import com.ada.movieflix.dto.AvaliacaoPorPaisDto;
import com.ada.movieflix.dto.FilmePopularDto;
import com.ada.movieflix.dto.GeneroMelhorAvaliacaoDto;
import com.ada.movieflix.dto.NotaMediaPorFaixaEtariaDto;
import com.ada.movieflix.dto.PaisMaisFilmesDto;
import com.ada.movieflix.dto.TopFilmePorGeneroDto;
import com.ada.movieflix.repository.ConsultasRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/consultas")
public class ConsultasController {

    private final ConsultasRepository consultasRepository;

    public ConsultasController(ConsultasRepository consultasRepository) {
        this.consultasRepository = consultasRepository;
    }

    @GetMapping("/avaliacoes-por-filme")
    public List<AvaliacaoPorFilmeDto> avaliacoesPorFilme() {
        return consultasRepository.buscarAvaliacoesPorFilme();
    }

    @GetMapping("/top-10-filmes-por-genero")
    public List<TopFilmePorGeneroDto> top10FilmesPorGenero() {
        return consultasRepository.buscarTop10FilmesPorGenero();
    }

    @GetMapping("/nota-media-por-faixa-etaria")
    public List<NotaMediaPorFaixaEtariaDto> notaMediaPorFaixaEtaria() {
        return consultasRepository.buscarNotaMediaPorFaixaEtaria();
    }

    @GetMapping("/avaliacoes-por-pais")
    public List<AvaliacaoPorPaisDto> avaliacoesPorPais() {
        return consultasRepository.buscarAvaliacoesPorPais();
    }

    @GetMapping("/analitica/avaliacoes-por-filme")
    public List<AvaliacaoPorFilmeAnaliticaDto> consultaAnaliticaAvaliacoesPorFilme() {
        return consultasRepository.buscarConsultaAnaliticaAvaliacoesPorFilme();
    }

    @GetMapping("/analitica/filmes-mais-populares")
    public List<FilmePopularDto> cincoFilmesMaisPopulares() {
        return consultasRepository.buscarCincoFilmesMaisPopulares();
    }

    @GetMapping("/analitica/genero-melhor-avaliacao-media")
    public List<GeneroMelhorAvaliacaoDto> generoComMelhorAvaliacaoMedia() {
        return consultasRepository.buscarGeneroComMelhorAvaliacaoMedia();
    }

    @GetMapping("/analitica/pais-que-mais-assiste-filmes")
    public List<PaisMaisFilmesDto> paisQueMaisAssisteFilmes() {
        return consultasRepository.buscarPaisQueMaisAssisteFilmes();
    }
}
