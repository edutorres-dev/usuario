package com.javanauta.usuario.infrastructure.repository;

import com.javanauta.usuario.infrastructure.entity.Usuario;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Repository responsável pelo acesso aos dados de Usuario.
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Verifica se existe um usuário cadastrado com o e-mail informado.
    boolean existsByEmail(String email);

    // Busca um usuário pelo e-mail, retornando um Optional.
    Optional<Usuario> findByEmail(String email);

    // Executa a exclusão do usuário pelo e-mail dentro de uma transação.
    @Transactional
    void deleteByEmail(String email);
}