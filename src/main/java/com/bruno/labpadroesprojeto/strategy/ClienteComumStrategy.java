package com.bruno.labpadroesprojeto.strategy;

import com.bruno.labpadroesprojeto.model.DadosAtendimento;
import com.bruno.labpadroesprojeto.model.TipoCliente;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ClienteComumStrategy implements PerfilClienteStrategy {

    @Override
    public TipoCliente suporta() {
        return TipoCliente.COMUM;
    }

    @Override
    public DadosAtendimento obterDadosAtendimento() {
        return new DadosAtendimento("NORMAL", BigDecimal.ZERO);
    }
}

