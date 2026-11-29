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

import com.fatec.sistemamudancas.entity.ClienteEntity;
import com.fatec.sistemamudancas.service.ClienteService;

/**
 * API REST de clientes.
 *
 * Base: http://localhost:8080/clienteapi
 */
@RestController
@RequestMapping("/clienteapi")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // CREATE - POST /clienteapi
    @PostMapping
    public ResponseEntity<ClienteEntity> salvar(@RequestBody ClienteEntity cliente) {
        ClienteEntity salvo = clienteService.salvar(cliente);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    // READ - GET /clienteapi
    @GetMapping
    public ResponseEntity<List<ClienteEntity>> buscarTodos() {
        return ResponseEntity.ok(clienteService.procurar());
    }

    // READ - GET /clienteapi/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ClienteEntity> buscarPorId(@PathVariable Integer id) {
        ClienteEntity cliente = clienteService.buscarPorId(id);

        if (cliente == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(cliente);
    }

    // UPDATE - PUT /clienteapi/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ClienteEntity> atualizar(
            @PathVariable Integer id,
            @RequestBody ClienteEntity cliente) {

        ClienteEntity atualizado = clienteService.atualizar(id, cliente);

        if (atualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(atualizado);
    }

    // DELETE - DELETE /clienteapi/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        if (!clienteService.excluir(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

}
