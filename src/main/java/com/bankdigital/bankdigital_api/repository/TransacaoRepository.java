package com.bankdigital.bankdigital_api.repository;

import com.bankdigital.bankdigital_api.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {
    List<Transacao> findByContaOrigemIdOrContaDestinoIdOrderByDataHoraDesc(Long contaOrigemId, Long contaDestinoId);
}
