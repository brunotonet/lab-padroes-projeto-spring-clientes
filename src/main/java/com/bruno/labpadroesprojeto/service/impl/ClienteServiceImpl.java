package com.bruno.labpadroesprojeto.service.impl;

import com.bruno.labpadroesprojeto.dto.ClientePatchRequest;
import com.bruno.labpadroesprojeto.dto.ClienteRequest;
import com.bruno.labpadroesprojeto.dto.ClienteResponse;
import com.bruno.labpadroesprojeto.dto.EnderecoResponse;
import com.bruno.labpadroesprojeto.exception.ConflitoException;
import com.bruno.labpadroesprojeto.exception.RecursoNaoEncontradoException;
import com.bruno.labpadroesprojeto.exception.RegraNegocioException;
import com.bruno.labpadroesprojeto.model.Cliente;
import com.bruno.labpadroesprojeto.model.DadosAtendimento;
import com.bruno.labpadroesprojeto.model.Endereco;
import com.bruno.labpadroesprojeto.model.TipoCliente;
import com.bruno.labpadroesprojeto.repository.ClienteRepository;
import com.bruno.labpadroesprojeto.repository.EnderecoRepository;
import com.bruno.labpadroesprojeto.service.ClienteService;
import com.bruno.labpadroesprojeto.service.ViaCepService;
import com.bruno.labpadroesprojeto.strategy.PerfilClienteStrategyFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Facade: centraliza o fluxo de cadastro/atualização de clientes.
 */
@Service
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final EnderecoRepository enderecoRepository;
    private final ViaCepService viaCepService;
    private final PerfilClienteStrategyFactory strategyFactory;

    public ClienteServiceImpl(
            ClienteRepository clienteRepository,
            EnderecoRepository enderecoRepository,
            ViaCepService viaCepService,
            PerfilClienteStrategyFactory strategyFactory
    ) {
        this.clienteRepository = clienteRepository;
        this.enderecoRepository = enderecoRepository;
        this.viaCepService = viaCepService;
        this.strategyFactory = strategyFactory;
    }

    @Override
    @Transactional
    public ClienteResponse criar(ClienteRequest request) {
        String email = request.getEmail().trim();
        if (clienteRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflitoException("E-mail já cadastrado");
        }

        String cepNormalizado = normalizarCepOu404(request.getCep());
        Endereco endereco = buscarOuCriarEndereco(cepNormalizado);

        Cliente cliente = new Cliente();
        cliente.setNome(request.getNome().trim());
        cliente.setEmail(email);
        cliente.setTipoCliente(request.getTipoCliente());
        cliente.setEndereco(endereco);
        aplicarDadosAtendimento(cliente, request.getTipoCliente());

        Cliente salvo = clienteRepository.save(cliente);
        return toResponse(salvo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado: " + id));
        return toResponse(cliente);
    }

    @Override
    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest request) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado: " + id));

        String novoEmail = request.getEmail().trim();
        if (!cliente.getEmail().equalsIgnoreCase(novoEmail) && clienteRepository.existsByEmailIgnoreCase(novoEmail)) {
            throw new ConflitoException("E-mail já cadastrado");
        }

        String cepNormalizado = normalizarCepOu404(request.getCep());
        Endereco endereco = buscarOuCriarEndereco(cepNormalizado);

        cliente.setNome(request.getNome().trim());
        cliente.setEmail(novoEmail);
        cliente.setTipoCliente(request.getTipoCliente());
        cliente.setEndereco(endereco);
        aplicarDadosAtendimento(cliente, request.getTipoCliente());

        Cliente salvo = clienteRepository.save(cliente);
        return toResponse(salvo);
    }

    @Override
    @Transactional
    public ClienteResponse atualizarParcial(Long id, ClientePatchRequest request) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado: " + id));

        if (request.getEmail() != null) {
            String novoEmail = request.getEmail().trim();
            if (!cliente.getEmail().equalsIgnoreCase(novoEmail) && clienteRepository.existsByEmailIgnoreCase(novoEmail)) {
                throw new ConflitoException("E-mail já cadastrado");
            }
            cliente.setEmail(novoEmail);
        }

        if (request.getNome() != null) {
            cliente.setNome(request.getNome().trim());
        }

        if (request.getCep() != null) {
            String cepNormalizado = normalizarCepOu404(request.getCep());
            Endereco endereco = buscarOuCriarEndereco(cepNormalizado);
            cliente.setEndereco(endereco);
        }

        TipoCliente tipoAtualizado = request.getTipoCliente() != null ? request.getTipoCliente() : cliente.getTipoCliente();
        if (request.getTipoCliente() != null) {
            cliente.setTipoCliente(request.getTipoCliente());
        }
        aplicarDadosAtendimento(cliente, tipoAtualizado);

        Cliente salvo = clienteRepository.save(cliente);
        return toResponse(salvo);
    }

    @Override
    @Transactional
    public void excluir(Long id) {
        if (!clienteRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Cliente não encontrado: " + id);
        }
        clienteRepository.deleteById(id);
    }

    private void aplicarDadosAtendimento(Cliente cliente, TipoCliente tipoCliente) {
        DadosAtendimento dados = strategyFactory.get(tipoCliente).obterDadosAtendimento();
        cliente.setPrioridadeAtendimento(dados.prioridadeAtendimento());
        cliente.setPercentualDesconto(dados.percentualDesconto());
    }

    private Endereco buscarOuCriarEndereco(String cepNormalizado) {
        Optional<Endereco> existente = enderecoRepository.findById(cepNormalizado);
        if (existente.isPresent()) {
            return existente.get();
        }

        EnderecoResponse viaCep = viaCepService.consultarCep(cepNormalizado);
        if (viaCep == null || Boolean.TRUE.equals(viaCep.getErro())) {
            throw new RecursoNaoEncontradoException("CEP não encontrado: " + cepNormalizado);
        }

        if (isBlank(viaCep.getLogradouro()) || isBlank(viaCep.getBairro()) || isBlank(viaCep.getLocalidade()) || isBlank(viaCep.getUf())) {
            throw new RegraNegocioException("Resposta inválida da ViaCEP para o CEP: " + cepNormalizado);
        }

        Endereco endereco = new Endereco();
        endereco.setCep(cepNormalizado);
        endereco.setLogradouro(viaCep.getLogradouro());
        endereco.setComplemento(viaCep.getComplemento());
        endereco.setBairro(viaCep.getBairro());
        endereco.setLocalidade(viaCep.getLocalidade());
        endereco.setUf(viaCep.getUf());

        return enderecoRepository.save(endereco);
    }

    private String normalizarCepOu404(String cep) {
        String normalizado = cep == null ? "" : cep.replaceAll("\\D", "");
        if (normalizado.length() != 8) {
            throw new RecursoNaoEncontradoException("CEP inválido: " + cep);
        }
        return normalizado;
    }

    private ClienteResponse toResponse(Cliente cliente) {
        ClienteResponse resp = new ClienteResponse();
        resp.setId(cliente.getId());
        resp.setNome(cliente.getNome());
        resp.setEmail(cliente.getEmail());
        resp.setTipoCliente(cliente.getTipoCliente());
        resp.setPrioridadeAtendimento(cliente.getPrioridadeAtendimento());
        resp.setPercentualDesconto(cliente.getPercentualDesconto());
        resp.setEndereco(toEnderecoResponse(cliente.getEndereco()));
        return resp;
    }

    private EnderecoResponse toEnderecoResponse(Endereco endereco) {
        EnderecoResponse resp = new EnderecoResponse();
        resp.setCep(endereco.getCep());
        resp.setLogradouro(endereco.getLogradouro());
        resp.setComplemento(endereco.getComplemento());
        resp.setBairro(endereco.getBairro());
        resp.setLocalidade(endereco.getLocalidade());
        resp.setUf(endereco.getUf());
        return resp;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}

