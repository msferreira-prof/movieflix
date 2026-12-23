package com.ada.movieflix.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "fato_avaliacoes")
public class FatoAvaliacao {

    @Id
    @Column(name = "id_avaliacao")
    private Long idAvaliacao;

    @Column(name = "usuario", columnDefinition = "TEXT")
    private String usuario;

    @Column(name = "filme", columnDefinition = "TEXT")
    private String filme;

    @Column(name = "nota", precision = 10, scale = 2)
    private BigDecimal nota;

    @Column(name = "data")
    private LocalDate data;

    public Long getIdAvaliacao() { return idAvaliacao; }
    public void setIdAvaliacao(Long idAvaliacao) { this.idAvaliacao = idAvaliacao; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getFilme() { return filme; }
    public void setFilme(String filme) { this.filme = filme; }
    public BigDecimal getNota() { return nota; }
    public void setNota(BigDecimal nota) { this.nota = nota; }
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
}
