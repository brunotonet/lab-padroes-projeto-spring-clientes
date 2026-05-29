package com.bruno.labpadroesprojeto.service;

import com.bruno.labpadroesprojeto.dto.ClientePatchRequest;
import com.bruno.labpadroesprojeto.dto.ClienteRequest;
import com.bruno.labpadroesprojeto.dto.ClienteResponse;

import java.util.List;

public interface ClienteService {
    ClienteResponse criar(ClienteRequest request);

    List<ClienteResponse> listar();

    ClienteResponse buscarPorId(Long id);

    ClienteResponse atualizar(Long id, ClienteRequest request);

    ClienteResponse atualizarParcial(Long id, ClientePatchRequest request);

    void excluir(Long id);
}

