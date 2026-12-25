package com.bankdigital.bankdigital_api.controller;

import com.bankdigital.bankdigital_api.dto.LimiteRequest;
import com.bankdigital.bankdigital_api.dto.PixRequest;
import com.bankdigital.bankdigital_api.dto.ValorRequest;
import com.bankdigital.bankdigital_api.model.Conta;
import com.bankdigital.bankdigital_api.model.Transacao;
import com.bankdigital.bankdigital_api.service.ContaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contas")
@CrossOrigin(origins = "*")
public class ContaController {

    private final ContaService contaService;

    public ContaController(ContaService contaService) {
        this.contaService = contaService;
    }

    @GetMapping("/{numeroConta}")
    public ResponseEntity<Conta> buscarConta(@PathVariable String numeroConta) {
        return ResponseEntity.ok(contaService.buscarPorNumero(numeroConta));
    }

    @PostMapping("/{numeroConta}/depositar")
    public ResponseEntity<Conta> depositar(@PathVariable String numeroConta, @RequestBody @Valid ValorRequest request) {
        return ResponseEntity.ok(contaService.depositar(numeroConta, request.valor()));
    }

    @PostMapping("/{numeroConta}/sacar")
    public ResponseEntity<Conta> sacar(@PathVariable String numeroConta, @RequestBody @Valid ValorRequest request) {
        return ResponseEntity.ok(contaService.sacar(numeroConta, request.valor()));
    }

    @PostMapping("/{numeroConta}/boleto")
    public ResponseEntity<Conta> pagarBoleto(@PathVariable String numeroConta, @RequestBody @Valid ValorRequest request) {
        return ResponseEntity.ok(contaService.pagarBoleto(numeroConta, request.valor()));
    }

    @PostMapping("/pix")
    public ResponseEntity<Map<String, String>> transferirPix(@RequestBody @Valid PixRequest request) {
        contaService.transferirPix(request.numeroContaOrigem(), request.numeroContaDestino(), request.valor());
        return ResponseEntity.ok(Map.of("mensagem", "Pix realizado com sucesso."));
    }

    @PostMapping("/{numeroConta}/caixinha/guardar")
    public ResponseEntity<Conta> guardarNaCaixinha(@PathVariable String numeroConta, @RequestBody @Valid ValorRequest request) {
        return ResponseEntity.ok(contaService.guardarNaCaixinha(numeroConta, request.valor()));
    }

    @PostMapping("/{numeroConta}/caixinha/resgatar")
    public ResponseEntity<Conta> resgatarDaCaixinha(@PathVariable String numeroConta, @RequestBody @Valid ValorRequest request) {
        return ResponseEntity.ok(contaService.resgatarDaCaixinha(numeroConta, request.valor()));
    }

    @PutMapping("/{numeroConta}/limite")
    public ResponseEntity<Conta> atualizarLimite(@PathVariable String numeroConta, @RequestBody @Valid LimiteRequest request) {
        return ResponseEntity.ok(contaService.atualizarLimiteChequeEspecial(numeroConta, request.novoLimite()));
    }

    @GetMapping("/{numeroConta}/extrato")
    public ResponseEntity<List<Transacao>> consultarExtrato(@PathVariable String numeroConta) {
        return ResponseEntity.ok(contaService.consultarExtrato(numeroConta));
    }
}
