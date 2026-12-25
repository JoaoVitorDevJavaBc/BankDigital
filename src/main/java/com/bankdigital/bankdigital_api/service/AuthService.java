package com.bankdigital.bankdigital_api.service;

import com.bankdigital.bankdigital_api.model.Conta;
import com.bankdigital.bankdigital_api.repository.ContaRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    private final ContaRepository contaRepository;
    private final JavaMailSender mailSender;
    private final Map<String, CodigoOtp> codigosAtivos = new ConcurrentHashMap<>();
    private final Map<String, String> sessoesValidas = new ConcurrentHashMap<>();

    private record CodigoOtp(String codigo, LocalDateTime expiracao) {}

    public AuthService(ContaRepository contaRepository, JavaMailSender mailSender) {
        this.contaRepository = contaRepository;
        this.mailSender = mailSender;
    }

    public String solicitarCodigo(String numeroConta) {
        Conta conta = contaRepository.findByNumeroConta(numeroConta)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada."));

        String codigo = String.format("%06d", new SecureRandom().nextInt(1000000));
        codigosAtivos.put(numeroConta, new CodigoOtp(codigo, LocalDateTime.now().plusMinutes(5)));

        SimpleMailMessage mensagem = new SimpleMailMessage();
        mensagem.setTo(conta.getCliente().getEmail());
        mensagem.setSubject("DigitalBank - Código de Verificação");
        mensagem.setText("Olá, " + conta.getCliente().getNome() + "!\n\nSeu código de acesso ao DigitalBank é: " + codigo + "\nVálido por 5 minutos.");
        mailSender.send(mensagem);

        return mascararEmail(conta.getCliente().getEmail());
    }

    public String validarCodigo(String numeroConta, String codigoDigitado) {
        CodigoOtp registro = codigosAtivos.get(numeroConta);
        if (registro == null || LocalDateTime.now().isAfter(registro.expiracao())) {
            codigosAtivos.remove(numeroConta);
            throw new IllegalArgumentException("Código expirado ou não solicitado.");
        }
        if (!registro.codigo().equals(codigoDigitado)) {
            throw new IllegalArgumentException("Código de verificação inválido.");
        }

        codigosAtivos.remove(numeroConta);
        String token = UUID.randomUUID().toString();
        sessoesValidas.put(token, numeroConta);
        return token;
    }

    private String mascararEmail(String email) {
        int arroba = email.indexOf('@');
        if (arroba <= 2) return "***" + email.substring(arroba);
        return email.substring(0, 2) + "***" + email.substring(arroba);
    }
}
