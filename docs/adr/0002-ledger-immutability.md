# ADR 0002 - Ledger Imutável

## Status

Aceita.

## Contexto

Em sistemas financeiros, saldo não deve depender apenas de um campo mutável. O sistema precisa explicar como um saldo foi formado, suportar auditoria, estorno, conciliação e investigação.

## Decisão

O módulo `ledger` será a fonte contábil das movimentações financeiras.

Lançamentos financeiros devem ser imutáveis. Correções serão feitas por novos lançamentos, como estornos ou ajustes, e não por alteração do histórico.

## Consequências

- O saldo pode ser projetado a partir dos lançamentos.
- Auditoria e conciliação ficam mais confiáveis.
- Regras de estorno ficam explícitas.
- O modelo inicial exige mais cuidado, mas fica mais próximo de sistemas financeiros reais.
