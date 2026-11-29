package com.fatec.sistemamudancas.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fatec.sistemamudancas.entity.MudancaEntity;
import com.fatec.sistemamudancas.repository.MudancaRepository;
import com.fatec.sistemamudancas.repository.OrcamentoRepository;

@Service
public class MudancaService {

    private final MudancaRepository mudancaRepository;
    private final OrcamentoRepository orcamentoRepository;

    public MudancaService(MudancaRepository mudancaRepository, OrcamentoRepository orcamentoRepository) {
        this.mudancaRepository = mudancaRepository;
        this.orcamentoRepository = orcamentoRepository;
    }

    @Transactional
    public MudancaEntity salvar(MudancaEntity mudanca) {
        validarOrcamento(mudanca);
        return mudancaRepository.save(mudanca);
    }

    @Transactional(readOnly = true)
    public List<MudancaEntity> procurar() {
        return mudancaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public MudancaEntity buscarPorId(Integer id) {
        return mudancaRepository.findById(id).orElse(null);
    }

    @Transactional
    public MudancaEntity atualizar(Integer id, MudancaEntity novosDados) {
        MudancaEntity mudanca = mudancaRepository.findById(id).orElse(null);

        if (mudanca == null) {
            return null;
        }

        validarOrcamento(novosDados);

        mudanca.setIdOrcamento(novosDados.getIdOrcamento());
        mudanca.setDataMudanca(novosDados.getDataMudanca());
        mudanca.setStatus(novosDados.getStatus());
        mudanca.setObservacoes(novosDados.getObservacoes());

        return mudancaRepository.save(mudanca);
    }

    /**
     * Exclui a mudança e informa se o registro existia.
     */
    @Transactional
    public boolean excluir(Integer id) {
        if (!mudancaRepository.existsById(id)) {
            return false;
        }

        mudancaRepository.deleteById(id);
        return true;
    }

    private void validarOrcamento(MudancaEntity mudanca) {
        if (mudanca.getIdOrcamento() == null || !orcamentoRepository.existsById(mudanca.getIdOrcamento())) {
            throw new IllegalArgumentException("O orçamento informado não existe.");
        }
    }

}
