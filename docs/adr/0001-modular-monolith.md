# ADR 0001 - Modular Monolith Como Base

## Status

Aceita.

## Contexto

O objetivo do projeto é aprender como funciona uma aplicação fintech realista. O sistema precisa cobrir domínio financeiro, persistência, segurança, mensageria, auditoria e observabilidade.

Começar diretamente com microsserviços aumentaria a complexidade operacional antes de o domínio estar bem definido.

## Decisão

Construir a aplicação inicialmente como um modular monolith em Spring Boot.

Cada módulo terá fronteiras claras:

- `api`;
- `application`;
- `domain`;
- `infrastructure`.

Microsserviços, workers e serviços externos só serão introduzidos quando houver pressão técnica real, como escala independente, isolamento operacional ou integração assíncrona complexa.

## Consequências

- Menor custo de desenvolvimento inicial.
- Mais foco em regra de negócio e consistência.
- Mais facilidade para testar transações de ponta a ponta.
- Possibilidade futura de extrair módulos com menos retrabalho.
