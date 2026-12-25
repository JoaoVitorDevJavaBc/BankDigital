package com.bankdigital.bankdigital_api.controller;

import com.bankdigital.bankdigital_api.dto.ClienteRequest;
import com.bankdigital.bankdigital_api.model.Cliente;
import com.bankdigital.bankdigital_api.model.Conta;
import com.bankdigital.bankdigital_api.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @PostMapping
    public ResponseEntity<Conta> cadastrar(@RequestBody @Valid ClienteRequest request) {
        Conta contaCriada = clienteService.cadastrarClienteEAbrirConta(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(contaCriada);
    }

    @GetMapping
    public ResponseEntity<List<Cliente>> listarTodos() {
        return ResponseEntity.ok(clienteService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(clienteService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cliente> atualizar(@PathVariable Long id, @RequestBody @Valid ClienteRequest request) {
        return ResponseEntity.ok(clienteService.atualizar(id, request));
    }

    @DeleteMapping("/conta/{contaId}")
    public ResponseEntity<Void> deletarConta(@PathVariable Long contaId) {
        clienteService.deletarContaECliente(contaId);
        return ResponseEntity.noContent().build();
    }
}
