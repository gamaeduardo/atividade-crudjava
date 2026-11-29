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

import com.fatec.sistemamudancas.entity.MudancaEntity;
import com.fatec.sistemamudancas.service.MudancaService;

/**
 * API REST de mudanças.
 *
 * Base: http://localhost:8080/mudancaapi
 */
@RestController
@RequestMapping("/mudancaapi")
public class MudancaController {

    private final MudancaService mudancaService;

    public MudancaController(MudancaService mudancaService) {
        this.mudancaService = mudancaService;
    }

    // CREATE - POST /mudancaapi
    @PostMapping
    public ResponseEntity<MudancaEntity> salvar(@RequestBody MudancaEntity mudanca) {
        MudancaEntity salva = mudancaService.salvar(mudanca);
        return ResponseEntity.status(HttpStatus.CREATED).body(salva);
    }

    // READ - GET /mudancaapi
    @GetMapping
    public ResponseEntity<List<MudancaEntity>> buscarTodos() {
        return ResponseEntity.ok(mudancaService.procurar());
    }

    // READ - GET /mudancaapi/{id}
    @GetMapping("/{id}")
    public ResponseEntity<MudancaEntity> buscarPorId(@PathVariable Integer id) {
        MudancaEntity mudanca = mudancaService.buscarPorId(id);

        if (mudanca == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(mudanca);
    }

    // UPDATE - PUT /mudancaapi/{id}
    @PutMapping("/{id}")
    public ResponseEntity<MudancaEntity> atualizar(
            @PathVariable Integer id,
            @RequestBody MudancaEntity mudanca) {

        MudancaEntity atualizada = mudancaService.atualizar(id, mudanca);

        if (atualizada == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(atualizada);
    }

    // DELETE - DELETE /mudancaapi/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        if (!mudancaService.excluir(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

}
