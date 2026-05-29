package com.bruno.labpadroesprojeto.repository;

import com.bruno.labpadroesprojeto.model.Endereco;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnderecoRepository extends JpaRepository<Endereco, String> {
}

