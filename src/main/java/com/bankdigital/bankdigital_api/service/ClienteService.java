package com.bankdigital.bankdigital_api.service;

import com.bankdigital.bankdigital_api.dto.ClienteRequest;
import com.bankdigital.bankdigital_api.model.Cliente;
import com.bankdigital.bankdigital_api.model.Conta;
import com.bankdigital.bankdigital_api.repository.ClienteRepository;
import com.bankdigital.bankdigital_api.repository.ContaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ContaRepository contaRepository;

    public ClienteService(ClienteRepository clienteRepository, ContaRepository contaRepository) {
        this.clienteRepository = clienteRepository;
        this.contaRepository = contaRepository;
    }

    @Transactional
    public Conta cadastrarClienteEAbrirConta(ClienteRequest request) {
        if (clienteRepository.existsByCpf(request.cpf())) {
            throw new IllegalArgumentException("CPF já cadastrado no sistema.");
        }

        Cliente cliente = new Cliente(
                request.nome(),
                request.cpf(),
                request.email(),
                request.dataNascimento(),
                request.celular()
        );
        cliente = clienteRepository.save(cliente);

        String numeroConta = String.format("%06d-%d", new Random().nextInt(999999), new Random().nextInt(9));
        Conta conta = new Conta(numeroConta, "0001", cliente);
        return contaRepository.save(conta);
    }

    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }

    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado."));
    }

    @Transactional
    public Cliente atualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscarPorId(id);
        cliente.setNome(request.nome());
        cliente.setDataNascimento(request.dataNascimento());
        cliente.setCelular(request.celular());
        return clienteRepository.save(cliente);
    }

    @Transactional
    public void deletarContaECliente(Long contaId) {
        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada."));

        if (conta.getSaldo().compareTo(BigDecimal.ZERO) != 0 || conta.getSaldoCaixinha().compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalStateException("Zere o saldo da conta e resgate a caixinha antes de encerrar.");
        }

        Cliente cliente = conta.getCliente();
        contaRepository.delete(conta);
        clienteRepository.delete(cliente);
    }
}
