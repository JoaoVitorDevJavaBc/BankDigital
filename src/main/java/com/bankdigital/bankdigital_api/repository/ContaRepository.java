package com.bankdigital.bankdigital_api.repository;

import com.bankdigital.bankdigital_api.model.Conta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ContaRepository extends JpaRepository<Conta, Long> {
    Optional<Conta> findByNumeroConta(String numeroConta);
    boolean existsByClienteId(Long clienteId);
}
