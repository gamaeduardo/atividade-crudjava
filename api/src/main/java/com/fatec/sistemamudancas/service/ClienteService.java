package com.fatec.sistemamudancas.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fatec.sistemamudancas.entity.ClienteEntity;
import com.fatec.sistemamudancas.repository.ClienteRepository;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public ClienteEntity salvar(ClienteEntity cliente) {
        return clienteRepository.save(cliente);
    }

    @Transactional(readOnly = true)
    public List<ClienteEntity> procurar() {
        return clienteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public ClienteEntity buscarPorId(Integer id) {
        return clienteRepository.findById(id).orElse(null);
    }

    @Transactional
    public ClienteEntity atualizar(Integer id, ClienteEntity novosDados) {
        ClienteEntity cliente = clienteRepository.findById(id).orElse(null);

        if (cliente == null) {
            return null;
        }

        cliente.setNomeCliente(novosDados.getNomeCliente());
        cliente.setCpf(novosDados.getCpf());
        cliente.setTelefone(novosDados.getTelefone());
        cliente.setEnderecoOrigem(novosDados.getEnderecoOrigem());

        return clienteRepository.save(cliente);
    }

    /**
     * Exclui o cliente e informa se o registro existia.
     */
    @Transactional
    public boolean excluir(Integer id) {
        if (!clienteRepository.existsById(id)) {
            return false;
        }

        clienteRepository.deleteById(id);
        return true;
    }

}
