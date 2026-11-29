package com.fatec.sistemamudancas.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fatec.sistemamudancas.entity.OrcamentoEntity;
import com.fatec.sistemamudancas.repository.ClienteRepository;
import com.fatec.sistemamudancas.repository.OrcamentoRepository;

@Service
public class OrcamentoService {

    private final OrcamentoRepository orcamentoRepository;
    private final ClienteRepository clienteRepository;

    public OrcamentoService(OrcamentoRepository orcamentoRepository, ClienteRepository clienteRepository) {
        this.orcamentoRepository = orcamentoRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public OrcamentoEntity salvar(OrcamentoEntity orcamento) {
        validarCliente(orcamento);
        return orcamentoRepository.save(orcamento);
    }

    @Transactional(readOnly = true)
    public List<OrcamentoEntity> procurar() {
        return orcamentoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public OrcamentoEntity buscarPorId(Integer id) {
        return orcamentoRepository.findById(id).orElse(null);
    }

    @Transactional
    public OrcamentoEntity atualizar(Integer id, OrcamentoEntity novosDados) {
        OrcamentoEntity orcamento = orcamentoRepository.findById(id).orElse(null);

        if (orcamento == null) {
            return null;
        }

        validarCliente(novosDados);

        orcamento.setIdCliente(novosDados.getIdCliente());
        orcamento.setEnderecoDestino(novosDados.getEnderecoDestino());
        orcamento.setValorEstimado(novosDados.getValorEstimado());
        orcamento.setDataOrcamento(novosDados.getDataOrcamento());

        return orcamentoRepository.save(orcamento);
    }

    /**
     * Exclui o orçamento e informa se o registro existia.
     */
    @Transactional
    public boolean excluir(Integer id) {
        if (!orcamentoRepository.existsById(id)) {
            return false;
        }

        orcamentoRepository.deleteById(id);
        return true;
    }

    private void validarCliente(OrcamentoEntity orcamento) {
        if (orcamento.getIdCliente() == null || !clienteRepository.existsById(orcamento.getIdCliente())) {
            throw new IllegalArgumentException("O cliente informado não existe.");
        }
    }

}
