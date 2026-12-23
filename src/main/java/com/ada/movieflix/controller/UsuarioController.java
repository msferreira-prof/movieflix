package com.ada.movieflix.controller;

import com.ada.movieflix.entity.Usuario;
import com.ada.movieflix.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuários", description = "Cadastro e consulta de usuários.")
public class UsuarioController {
    
    private final UsuarioRepository usuarioRepo;

    public UsuarioController(UsuarioRepository usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    @GetMapping
    @Operation(summary = "Listar usuários")
    public List<Usuario> listar() {
        return usuarioRepo.findAll();
    }

    @PostMapping
    @Operation(summary = "Criar usuário")
    public Usuario criar(@RequestBody Usuario usuario) {
        return usuarioRepo.save(usuario);
    }
}