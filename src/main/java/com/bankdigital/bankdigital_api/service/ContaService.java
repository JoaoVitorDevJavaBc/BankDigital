package com.bankdigital.bankdigital_api.service;

import com.bankdigital.bankdigital_api.model.Conta;
import com.bankdigital.bankdigital_api.model.TipoTransacao;
import com.bankdigital.bankdigital_api.model.Transacao;
import com.bankdigital.bankdigital_api.repository.ContaRepository;
import com.bankdigital.bankdigital_api.repository.TransacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ContaService {

    private final ContaRepository contaRepository;
    private final TransacaoRepository transacaoRepository;

    public ContaService(ContaRepository contaRepository, TransacaoRepository transacaoRepository) {
        this.contaRepository = contaRepository;
        this.transacaoRepository = transacaoRepository;
    }

    public Conta buscarPorNumero(String numeroConta) {
        return contaRepository.findByNumeroConta(numeroConta)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada: " + numeroConta));
    }

    @Transactional
    public Conta depositar(String numeroConta, BigDecimal valor) {
        Conta conta = buscarPorNumero(numeroConta);
        conta.setSaldo(conta.getSaldo().add(valor));
        contaRepository.save(conta);

        transacaoRepository.save(new Transacao(TipoTransacao.DEPOSITO, valor, null, conta));
        return conta;
    }

    @Transactional
    public Conta sacar(String numeroConta, BigDecimal valor) {
        Conta conta = buscarPorNumero(numeroConta);
        validarSaldoComChequeEspecial(conta, valor);

        conta.setSaldo(conta.getSaldo().subtract(valor));
        contaRepository.save(conta);

        transacaoRepository.save(new Transacao(TipoTransacao.SAQUE, valor, conta, null));
        return conta;
    }

    @Transactional
    public Conta pagarBoleto(String numeroConta, BigDecimal valor) {
        Conta conta = buscarPorNumero(numeroConta);
        validarSaldoComChequeEspecial(conta, valor);

        conta.setSaldo(conta.getSaldo().subtract(valor));
        contaRepository.save(conta);

        transacaoRepository.save(new Transacao(TipoTransacao.BOLETO, valor, conta, null));
        return conta;
    }

    @Transactional
    public void transferirPix(String numeroOrigem, String numeroDestino, BigDecimal valor) {
        if (numeroOrigem.equals(numeroDestino)) {
            throw new IllegalArgumentException("A conta de destino deve ser diferente da origem.");
        }

        Conta origem = buscarPorNumero(numeroOrigem);
        Conta destino = buscarPorNumero(numeroDestino);

        validarSaldoComChequeEspecial(origem, valor);

        origem.setSaldo(origem.getSaldo().subtract(valor));
        destino.setSaldo(destino.getSaldo().add(valor));

        contaRepository.save(origem);
        contaRepository.save(destino);

        transacaoRepository.save(new Transacao(TipoTransacao.PIX, valor, origem, destino));
    }

    @Transactional
    public Conta guardarNaCaixinha(String numeroConta, BigDecimal valor) {
        Conta conta = buscarPorNumero(numeroConta);
        if (conta.getSaldo().compareTo(valor) < 0) {
            throw new IllegalArgumentException("Saldo em conta insuficiente para guardar na caixinha.");
        }

        conta.setSaldo(conta.getSaldo().subtract(valor));
        conta.setSaldoCaixinha(conta.getSaldoCaixinha().add(valor));
        contaRepository.save(conta);

        transacaoRepository.save(new Transacao(TipoTransacao.CAIXINHA_GUARDAR, valor, conta, conta));
        return conta;
    }

    @Transactional
    public Conta resgatarDaCaixinha(String numeroConta, BigDecimal valor) {
        Conta conta = buscarPorNumero(numeroConta);
        if (conta.getSaldoCaixinha().compareTo(valor) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente na caixinha.");
        }

        conta.setSaldoCaixinha(conta.getSaldoCaixinha().subtract(valor));
        conta.setSaldo(conta.getSaldo().add(valor));
        contaRepository.save(conta);

        transacaoRepository.save(new Transacao(TipoTransacao.CAIXINHA_RESGATAR, valor, conta, conta));
        return conta;
    }

    @Transactional
    public Conta atualizarLimiteChequeEspecial(String numeroConta, BigDecimal novoLimite) {
        Conta conta = buscarPorNumero(numeroConta);
        conta.setLimiteChequeEspecial(novoLimite);
        return contaRepository.save(conta);
    }

    public List<Transacao> consultarExtrato(String numeroConta) {
        Conta conta = buscarPorNumero(numeroConta);
        return transacaoRepository.findByContaOrigemIdOrContaDestinoIdOrderByDataHoraDesc(conta.getId(), conta.getId());
    }

    private void validarSaldoComChequeEspecial(Conta conta, BigDecimal valor) {
        BigDecimal poderDeCompra = conta.getSaldo().add(conta.getLimiteChequeEspecial());
        if (poderDeCompra.compareTo(valor) < 0) {
            throw new IllegalArgumentException("Saldo e limite de cheque especial insuficientes.");
        }
    }
}
