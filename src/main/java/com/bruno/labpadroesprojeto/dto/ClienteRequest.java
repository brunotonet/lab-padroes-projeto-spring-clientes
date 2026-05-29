package com.bruno.labpadroesprojeto.dto;

import com.bruno.labpadroesprojeto.model.TipoCliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ClienteRequest {

    @NotBlank
    @Size(min = 3, max = 120)
    private String nome;

    @NotBlank
    @Email
    @Size(max = 200)
    private String email;

    @NotNull
    private TipoCliente tipoCliente;

    @NotBlank
    @Pattern(regexp = "\\d{8}|\\d{5}-\\d{3}", message = "CEP deve ter 8 dígitos (com ou sem hífen)")
    private String cep;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public TipoCliente getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(TipoCliente tipoCliente) {
        this.tipoCliente = tipoCliente;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }
}

