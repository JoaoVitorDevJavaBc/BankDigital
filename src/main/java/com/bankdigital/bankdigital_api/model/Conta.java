package com.bankdigital.bankdigital_api.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "contas")
public class Conta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String numeroConta;

    @Column(nullable = false)
    private String agencia;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal saldo = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal limiteChequeEspecial = new BigDecimal("500.00");

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoCaixinha = BigDecimal.ZERO;

    @OneToOne
    @JoinColumn(name = "cliente_id", nullable = false, unique = true)
    private Cliente cliente;

    public Conta() {}

    public Conta(String numeroConta, String agencia, Cliente cliente) {
        this.numeroConta = numeroConta;
        this.agencia = agencia;
        this.saldo = BigDecimal.ZERO;
        this.limiteChequeEspecial = new BigDecimal("500.00");
        this.saldoCaixinha = BigDecimal.ZERO;
        this.cliente = cliente;
    }

    public Long getId() { return id; }
    public String getNumeroConta() { return numeroConta; }
    public void setNumeroConta(String numeroConta) { this.numeroConta = numeroConta; }
    public String getAgencia() { return agencia; }
    public void setAgencia(String agencia) { this.agencia = agencia; }
    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }
    public BigDecimal getLimiteChequeEspecial() { return limiteChequeEspecial; }
    public void setLimiteChequeEspecial(BigDecimal limiteChequeEspecial) { this.limiteChequeEspecial = limiteChequeEspecial; }
    public BigDecimal getSaldoCaixinha() { return saldoCaixinha; }
    public void setSaldoCaixinha(BigDecimal saldoCaixinha) { this.saldoCaixinha = saldoCaixinha; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
}
