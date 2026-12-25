package com.bankdigital.bankdigital_api.controller;

import com.bankdigital.bankdigital_api.dto.StripeDepositoResponse;
import com.bankdigital.bankdigital_api.dto.ValorRequest;
import com.bankdigital.bankdigital_api.model.Conta;
import com.bankdigital.bankdigital_api.service.StripeService;
import com.stripe.exception.StripeException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/pagamentos")
@CrossOrigin(origins = "*")
public class PagamentoStripeController {

    private final StripeService stripeService;

    public PagamentoStripeController(StripeService stripeService) {
        this.stripeService = stripeService;
    }

    @PostMapping("/deposito-stripe/{numeroConta}")
    public ResponseEntity<StripeDepositoResponse> criarDepositoStripe(
            @PathVariable String numeroConta,
            @RequestBody @Valid ValorRequest request) throws StripeException {
        return ResponseEntity.ok(stripeService.criarSessaoDeposito(numeroConta, request.valor()));
    }

    @GetMapping("/sucesso")
    public ResponseEntity<Conta> confirmarSucesso(@RequestParam("session_id") String sessionId) throws StripeException {
        return ResponseEntity.ok(stripeService.confirmarDepositoStripe(sessionId));
    }

    @GetMapping("/cancelado")
    public ResponseEntity<Map<String, String>> cancelado() {
        return ResponseEntity.ok(Map.of("mensagem", "Depósito via Stripe cancelado."));
    }
}
