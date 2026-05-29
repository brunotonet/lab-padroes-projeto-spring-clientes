package com.bruno.labpadroesprojeto.strategy;

import com.bruno.labpadroesprojeto.model.DadosAtendimento;
import com.bruno.labpadroesprojeto.model.TipoCliente;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ClienteVipStrategy implements PerfilClienteStrategy {

    @Override
    public TipoCliente suporta() {
        return TipoCliente.VIP;
    }

    @Override
    public DadosAtendimento obterDadosAtendimento() {
        return new DadosAtendimento("ALTA", BigDecimal.valueOf(10));
    }
}

