# DigitalBank

Núcleo financeiro construído em Java. Menos fachada, mais motor.

## Stack
- **Core:** Java 21 & Spring Boot
- **Persistência:** MySQL & Spring Data JPA
- **Pagamentos:** Stripe Checkout API
- **Segurança:** HTTPS (SSL/TLS) & Autenticação 2FA

## Escopo
- Operações bancárias transacionais e rastreabilidade em extrato
- Gestão de limite, reservas e liquidação externa
- Interface web integrada

## Arquitetura
```text
src/main/java/com/bankdigital/bankdigital_api
├── controller
├── dto
├── model
├── repository
└── service
```

## Execução
Configure as variáveis de ambiente (`DB_PASSWORD`, `STRIPE_SECRET_KEY`, `MAIL_USERNAME`, `MAIL_PASSWORD`) e inicie a aplicação na porta `8443`.

As regras de negócio estão nos serviços. Explore o código.
