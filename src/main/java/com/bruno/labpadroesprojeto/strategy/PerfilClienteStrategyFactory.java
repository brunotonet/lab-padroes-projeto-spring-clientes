package com.bruno.labpadroesprojeto.strategy;

import com.bruno.labpadroesprojeto.exception.RegraNegocioException;
import com.bruno.labpadroesprojeto.model.TipoCliente;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class PerfilClienteStrategyFactory {

    private final Map<TipoCliente, PerfilClienteStrategy> strategies;

    public PerfilClienteStrategyFactory(List<PerfilClienteStrategy> strategies) {
        this.strategies = new EnumMap<>(TipoCliente.class);
        for (PerfilClienteStrategy strategy : strategies) {
            TipoCliente tipo = strategy.suporta();
            if (this.strategies.putIfAbsent(tipo, strategy) != null) {
                throw new IllegalStateException("Estratégia duplicada para o tipo: " + tipo);
            }
        }
    }

    public PerfilClienteStrategy get(TipoCliente tipoCliente) {
        PerfilClienteStrategy strategy = strategies.get(tipoCliente);
        if (strategy == null) {
            throw new RegraNegocioException("Tipo de cliente sem estratégia cadastrada: " + tipoCliente);
        }
        return strategy;
    }
}

