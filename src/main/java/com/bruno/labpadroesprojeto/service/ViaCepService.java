package com.bruno.labpadroesprojeto.service;

import com.bruno.labpadroesprojeto.dto.EnderecoResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "viaCepClient", url = "${viacep.base-url}")
public interface ViaCepService {

    @GetMapping("/{cep}/json/")
    EnderecoResponse consultarCep(@PathVariable("cep") String cep);
}

