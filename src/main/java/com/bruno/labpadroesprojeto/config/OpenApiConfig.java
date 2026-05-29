package com.bruno.labpadroesprojeto.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "lab-padroes-projeto-spring-clientes",
                description = "API REST didática para cadastro de clientes (Singleton, Strategy, Repository, Facade).",
                version = "v1"
        )
)
public class OpenApiConfig {
}

