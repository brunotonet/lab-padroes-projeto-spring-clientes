package com.bruno.labpadroesprojeto.strategy;

import com.bruno.labpadroesprojeto.model.DadosAtendimento;
import com.bruno.labpadroesprojeto.model.TipoCliente;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ClienteEmpresaStrategy implements PerfilClienteStrategy {

    @Override
    public TipoCliente suporta() {
        return TipoCliente.EMPRESA;
    }

    @Override
    public DadosAtendimento obterDadosAtendimento() {
        return new DadosAtendimento("CORPORATIVA", BigDecimal.valueOf(15));
    }
}

