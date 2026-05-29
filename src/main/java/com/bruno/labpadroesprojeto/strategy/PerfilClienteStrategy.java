package com.bruno.labpadroesprojeto.strategy;

import com.bruno.labpadroesprojeto.model.DadosAtendimento;
import com.bruno.labpadroesprojeto.model.TipoCliente;

public interface PerfilClienteStrategy {
    TipoCliente suporta();

    DadosAtendimento obterDadosAtendimento();
}

