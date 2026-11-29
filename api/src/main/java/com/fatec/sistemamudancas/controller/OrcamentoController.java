package com.fatec.sistemamudancas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fatec.sistemamudancas.entity.OrcamentoEntity;
import com.fatec.sistemamudancas.service.OrcamentoService;

/**
 * API REST de orçamentos.
 *
 * Base: http://localhost:8080/orcamentoapi
 */
@RestController
@RequestMapping("/orcamentoapi")
public class OrcamentoController {

    private final OrcamentoService orcamentoService;

    public OrcamentoController(OrcamentoService orcamentoService) {
        this.orcamentoService = orcamentoService;
    }

    // CREATE - POST /orcamentoapi
    @PostMapping
    public ResponseEntity<OrcamentoEntity> salvar(@RequestBody OrcamentoEntity orcamento) {
        OrcamentoEntity salvo = orcamentoService.salvar(orcamento);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    // READ - GET /orcamentoapi
    @GetMapping
    public ResponseEntity<List<OrcamentoEntity>> buscarTodos() {
        return ResponseEntity.ok(orcamentoService.procurar());
    }

    // READ - GET /orcamentoapi/{id}
    @GetMapping("/{id}")
    public ResponseEntity<OrcamentoEntity> buscarPorId(@PathVariable Integer id) {
        OrcamentoEntity orcamento = orcamentoService.buscarPorId(id);

        if (orcamento == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(orcamento);
    }

    // UPDATE - PUT /orcamentoapi/{id}
    @PutMapping("/{id}")
    public ResponseEntity<OrcamentoEntity> atualizar(
            @PathVariable Integer id,
            @RequestBody OrcamentoEntity orcamento) {

        OrcamentoEntity atualizado = orcamentoService.atualizar(id, orcamento);

        if (atualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(atualizado);
    }

    // DELETE - DELETE /orcamentoapi/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        if (!orcamentoService.excluir(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

}
