package com.javanauta.usuario.infrastructure.repository;

import com.javanauta.usuario.infrastructure.entity.Telefone;
import org.springframework.data.jpa.repository.JpaRepository;

// Repository responsável pelo acesso aos dados de Telefone.
// JpaRepository fornece automaticamente operações de CRUD.
// Telefone representa a entidade gerenciada.
// Long representa o tipo do ID da entidade.
public interface TelefoneRepository extends JpaRepository<Telefone,Long> {
}
