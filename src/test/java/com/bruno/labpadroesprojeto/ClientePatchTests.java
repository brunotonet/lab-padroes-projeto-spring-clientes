package com.bruno.labpadroesprojeto;

import com.bruno.labpadroesprojeto.dto.EnderecoResponse;
import com.bruno.labpadroesprojeto.service.ViaCepService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ClientePatchTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ViaCepService viaCepService;

    @Test
    void patchDeveAtualizarSomenteCep() throws Exception {
        when(viaCepService.consultarCep(eq("01001000"))).thenReturn(endereco("01001000", "Praça da Sé", "Sé", "São Paulo", "SP"));
        when(viaCepService.consultarCep(eq("97110580"))).thenReturn(endereco("97110580", "Rua Pedro Américo", "Camobi", "Santa Maria", "RS"));

        String postBody = """
                {
                  "nome": "Bruno Tonet",
                  "email": "bruno@email.com",
                  "tipoCliente": "VIP",
                  "cep": "01001-000"
                }
                """;

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(postBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.endereco.cep").value("01001000"));

        String patchBody = """
                { "cep": "97110580" }
                """;

        mockMvc.perform(patch("/clientes/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.endereco.cep").value("97110580"))
                .andExpect(jsonPath("$.endereco.localidade").value("Santa Maria"))
                .andExpect(jsonPath("$.nome").value("Bruno Tonet"))
                .andExpect(jsonPath("$.tipoCliente").value("VIP"))
                .andExpect(jsonPath("$.prioridadeAtendimento").value("ALTA"))
                .andExpect(jsonPath("$.percentualDesconto").value(10));
    }

    private EnderecoResponse endereco(String cep, String logradouro, String bairro, String localidade, String uf) {
        EnderecoResponse e = new EnderecoResponse();
        e.setCep(cep);
        e.setLogradouro(logradouro);
        e.setComplemento("");
        e.setBairro(bairro);
        e.setLocalidade(localidade);
        e.setUf(uf);
        return e;
    }
}

