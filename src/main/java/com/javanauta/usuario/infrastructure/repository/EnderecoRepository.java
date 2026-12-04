package com.javanauta.usuario.infrastructure.repository;

import com.javanauta.usuario.infrastructure.entity.Endereco;
import org.springframework.data.jpa.repository.JpaRepository;



// Repository responsável pelo acesso aos dados de Endereco.
// JpaRepository fornece automaticamente operações de CRUD.
// Endereco representa a entidade gerenciada.
// Long representa o tipo do ID da entidade.
public interface EnderecoRepository extends JpaRepository<Endereco,Long> {
}
