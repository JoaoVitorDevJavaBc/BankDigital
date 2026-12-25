package com.bankdigital.bankdigital_api.service;

import com.bankdigital.bankdigital_api.dto.StripeDepositoResponse;
import com.bankdigital.bankdigital_api.model.Conta;
import com.bankdigital.bankdigital_api.model.TipoTransacao;
import com.bankdigital.bankdigital_api.model.Transacao;
import com.bankdigital.bankdigital_api.repository.ContaRepository;
import com.bankdigital.bankdigital_api.repository.TransacaoRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class StripeService {

    @Value("${stripe.secret.key}")
    private String stripeSecretKey;

    private final ContaRepository contaRepository;
    private final TransacaoRepository transacaoRepository;

    public StripeService(ContaRepository contaRepository, TransacaoRepository transacaoRepository) {
        this.contaRepository = contaRepository;
        this.transacaoRepository = transacaoRepository;
    }

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeSecretKey;
    }

    public StripeDepositoResponse criarSessaoDeposito(String numeroConta, BigDecimal valor) throws StripeException {
        Conta conta = contaRepository.findByNumeroConta(numeroConta)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada."));

        long valorEmCentavos = valor.multiply(new BigDecimal("100")).longValue();

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl("https://localhost:8443/?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl("https://localhost:8443/")
                .putMetadata("numeroConta", conta.getNumeroConta())
                .putMetadata("valorDeposito", valor.toString())
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("brl")
                                                .setUnitAmount(valorEmCentavos)
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName("Depósito DigitalBank - Conta " + conta.getNumeroConta())
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                )
                .build();

        Session session = Session.create(params);
        return new StripeDepositoResponse(session.getId(), session.getUrl(), session.getStatus());
    }

    @Transactional
    public Conta confirmarDepositoStripe(String sessionId) throws StripeException {
        Session session = Session.retrieve(sessionId);

        if (!"paid".equalsIgnoreCase(session.getPaymentStatus())) {
            throw new IllegalStateException("Pagamento ainda não foi concluído no Stripe.");
        }

        String numeroConta = session.getMetadata().get("numeroConta");
        BigDecimal valor = new BigDecimal(session.getMetadata().get("valorDeposito"));

        Conta conta = contaRepository.findByNumeroConta(numeroConta)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada."));

        conta.setSaldo(conta.getSaldo().add(valor));
        contaRepository.save(conta);

        transacaoRepository.save(new Transacao(TipoTransacao.DEPOSITO_STRIPE, valor, null, conta));
        return conta;
    }
}
