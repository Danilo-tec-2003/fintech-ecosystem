# Fintech Ecosystem

Backend de estudo para construir uma plataforma fintech realista, com foco em Java, Spring Boot, arquitetura modular, domínio financeiro, testes, segurança, mensageria e práticas de produção.

Este projeto não tenta parecer grande no primeiro commit. A proposta é evoluir como um sistema profissional: cada módulo precisa ter regra de negócio clara, persistência correta, testes e justificativa arquitetural.

## Objetivo

Desenvolver e entender como funciona, na prática, uma aplicação de fintech:

- Cadastro e verificação de clientes.
- Abertura e ciclo de vida de contas.
- Carteira digital e saldo.
- Ledger financeiro imutável.
- Pagamentos, transferências e estornos.
- Idempotência em APIs financeiras.
- Auditoria e trilha de eventos.
- Mensageria assíncrona com Kafka.
- Segurança com autenticação e autorização.
- Observabilidade, métricas e logs.
- Testes unitários, integração e arquitetura.

O foco técnico é construir uma base que demonstre maturidade de desenvolvedor pleno: domínio bem modelado, camadas claras, transações consistentes, infraestrutura realista e evolução incremental.

## Stack

| Área | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 3.5.x |
| API | Spring Web + Bean Validation |
| Banco | PostgreSQL 16 |
| Persistência | Spring Data JPA |
| Migrations | Flyway |
| Segurança | Spring Security + OAuth2 Resource Server |
| Mensageria | Apache Kafka |
| Observabilidade | Spring Actuator + Micrometer + Prometheus |
| Documentação API | SpringDoc OpenAPI / Swagger |
| Testes | JUnit 5, AssertJ, Spring Boot Test |
| Integração | Testcontainers |
| Arquitetura | ArchUnit |
| Ambiente local | Docker Compose |

## Decisão Arquitetural

A base começa como um **modular monolith**.

Essa escolha é intencional. Um ecossistema fintech pode virar microsserviços, mas começar distribuído cedo demais costuma esconder problemas de modelagem. Primeiro o projeto precisa provar:

- fronteiras de domínio bem definidas;
- regras financeiras consistentes;
- transações controladas;
- banco modelado corretamente;
- testes confiáveis;
- eventos de domínio claros.

Quando houver necessidade real, alguns fluxos podem ser extraídos para serviços ou workers separados.

## Módulos

| Módulo | Responsabilidade |
|---|---|
| `customer` | Cadastro de cliente, dados pessoais, status cadastral. |
| `compliance` | KYC, validação documental, regras regulatórias. |
| `account` | Conta digital, status, bloqueio, encerramento. |
| `ledger` | Lançamentos financeiros imutáveis e saldo contábil. |
| `payment` | Pagamentos, transferências, estornos e idempotência. |
| `risk` | Análise de risco, antifraude e decisões automáticas. |
| `audit` | Auditoria, outbox e rastreabilidade de eventos sensíveis. |
| `notification` | Notificações assíncronas por eventos. |
| `shared` | Componentes compartilhados: erro, configuração, eventos, value objects. |

## Estrutura

```text
src/main/java/br/com/danilo/fintechecosystem
├── account
│   ├── api
│   ├── application
│   ├── domain
│   └── infrastructure/persistence
├── audit
│   ├── application
│   ├── domain
│   └── infrastructure/persistence
├── compliance
│   ├── application
│   └── domain
├── customer
│   ├── api
│   ├── application
│   ├── domain
│   └── infrastructure/persistence
├── ledger
│   ├── api
│   ├── application
│   ├── domain
│   └── infrastructure/persistence
├── notification
│   ├── application
│   ├── domain
│   └── infrastructure/messaging
├── payment
│   ├── api
│   ├── application
│   ├── domain
│   └── infrastructure/persistence
├── risk
│   ├── application
│   └── domain
└── shared
    ├── api/error
    ├── config
    ├── domain
    └── event
```

### Regra das Camadas

| Camada | Pode conhecer | Nao deve conhecer |
|---|---|---|
| `domain` | Java puro, value objects, regras de negócio | Spring, JPA, Kafka, HTTP |
| `application` | Casos de uso, ports, transações | Controller, entidade JPA concreta |
| `api` | DTOs, controllers, validação HTTP | SQL, Kafka, regras profundas |
| `infrastructure` | JPA, Kafka, adapters, integrações externas | Decisão de negócio que pertence ao domínio |

Existe um teste com ArchUnit para proteger a regra principal: classes em `domain` não devem depender de Spring, JPA ou Hibernate.

## Conceitos de Fintech Que o Projeto Deve Praticar

### Ledger Imutável

Saldo não deve ser tratado apenas como um campo atualizado livremente. A fonte contábil deve ser uma lista de lançamentos:

- débito;
- crédito;
- referência da operação;
- data;
- moeda;
- status;
- correlação.

O saldo pode ser projetado a partir do ledger, mas o histórico financeiro não deve ser apagado ou reescrito sem trilha.

### Idempotência

Endpoints financeiros precisam suportar repetição segura. Se o cliente repetir uma requisição com a mesma chave idempotente, o sistema deve devolver o mesmo resultado, não criar uma nova transação.

Exemplo futuro:

```http
POST /api/v1/payments
Idempotency-Key: 0d4c2e2a-7a63-45fa-81ce-2b63bc83d2d4
```

### Transações Atômicas

Operações financeiras devem concluir por inteiro ou falhar por inteiro. Exemplo:

- criar pagamento;
- debitar carteira de origem;
- creditar carteira de destino;
- registrar ledger;
- gravar evento de outbox.

Se qualquer etapa crítica falhar, a operação principal precisa ser revertida.

### Outbox Pattern

Eventos para Kafka não devem ser publicados diretamente no meio da transação de negócio sem controle. A abordagem alvo:

1. Gravar a alteração de negócio.
2. Gravar um evento em `audit.outbox_event` na mesma transação.
3. Um publisher assíncrono lê a outbox e publica no Kafka.
4. O evento é marcado como publicado.

Isso evita perda de evento quando o banco confirma mas o Kafka falha.

### Auditoria

Eventos sensíveis devem ser rastreáveis:

- quem fez;
- quando fez;
- de onde fez;
- qual recurso foi afetado;
- antes/depois quando aplicável;
- correlation id da requisição.

### Segurança

A evolução alvo é autenticação via OAuth2/JWT e autorização por escopos:

- `customer:write`;
- `account:read`;
- `payment:create`;
- `ledger:read`;
- `admin:audit`.

No início, o projeto usa Spring Security com HTTP Basic para manter a aplicação protegida enquanto o fluxo OAuth2 ainda não é implementado.

### Observabilidade

O projeto deve expor:

- health checks;
- métricas Prometheus;
- logs com correlation id;
- tempo de resposta por endpoint;
- contadores de pagamentos aprovados/rejeitados;
- métricas de fila/outbox.

## Como Rodar Localmente

### Requisitos

- Java 21.
- Maven 3.9+.
- Docker e Docker Compose.

### Subir infraestrutura

```bash
cp .env.example .env
docker compose up -d
```

Serviços:

| Serviço | URL |
|---|---|
| API | `http://localhost:8080` |
| Swagger | `http://localhost:8080/swagger-ui.html` |
| Actuator Health | `http://localhost:8080/actuator/health` |
| Kafka UI | `http://localhost:8090` |
| PostgreSQL | `localhost:5432` |

### Rodar aplicação

```bash
mvn spring-boot:run
```

### Rodar testes

```bash
mvn test
```

## Roadmap Técnico

### Fase 0 - Fundação

- [x] Projeto Spring Boot Java 21.
- [x] Estrutura modular por domínio.
- [x] PostgreSQL no Docker Compose.
- [x] Kafka no Docker Compose.
- [x] Flyway configurado.
- [x] Spring Security inicial.
- [x] Actuator e Prometheus.
- [x] SpringDoc OpenAPI.
- [x] Value object `Money`.
- [x] Teste arquitetural com ArchUnit.

### Fase 1 - Customer + Compliance

- [ ] Criar cliente.
- [ ] Validar documento e email.
- [ ] Status `PENDING_KYC`.
- [ ] Fluxo de aprovação/reprovação KYC.
- [ ] Persistência com JPA.
- [ ] Migrations de tabelas.
- [ ] Testes unitários e integração.

### Fase 2 - Account

- [ ] Abrir conta para cliente aprovado.
- [ ] Bloquear conta.
- [ ] Encerrar conta.
- [ ] Impedir conta ativa para cliente sem KYC aprovado.
- [ ] Registrar auditoria de mudança de status.

### Fase 3 - Ledger

- [ ] Criar contas contábeis internas.
- [ ] Registrar lançamentos de débito/crédito.
- [ ] Garantir soma zero em partidas dobradas.
- [ ] Consultar saldo projetado.
- [ ] Impedir alteração/deleção de lançamento financeiro.

### Fase 4 - Payment

- [ ] Criar pagamento interno.
- [ ] Validar saldo disponível.
- [ ] Aplicar idempotência.
- [ ] Autorizar/rejeitar pagamento.
- [ ] Estornar pagamento.
- [ ] Criar ledger entries a partir da operação.

### Fase 5 - Eventos e Assincronia

- [ ] Implementar outbox.
- [ ] Publicar eventos no Kafka.
- [ ] Consumir evento para notificação.
- [ ] Criar dead letter topic.
- [ ] Testes de integração com Kafka via Testcontainers.

### Fase 6 - Segurança Real

- [ ] Integrar Keycloak ou outro provedor OAuth2 local.
- [ ] Trocar HTTP Basic por JWT.
- [ ] Criar autorização por escopos.
- [ ] Proteger endpoints sensíveis.
- [ ] Registrar usuário autenticado na auditoria.

### Fase 7 - Observabilidade e Produção

- [ ] Logs estruturados com correlation id.
- [ ] Métricas por fluxo financeiro.
- [ ] Dashboard Prometheus/Grafana.
- [ ] Health checks por dependência.
- [ ] GitHub Actions com build e testes.
- [ ] Dockerfile da aplicação.

## Regras de Negócio Que Devem Ser Preservadas

- Cliente sem KYC aprovado não abre conta ativa.
- Conta bloqueada não envia pagamento.
- Pagamento precisa ser idempotente.
- Dinheiro usa `BigDecimal`, nunca `double`.
- Operação financeira deve registrar ledger.
- Ledger não deve ser apagado.
- Estorno não deleta pagamento original.
- Eventos sensíveis geram auditoria.
- Publicação assíncrona deve usar outbox.
- Regra de negócio fica no domínio, não no controller.

## Padrao de Desenvolvimento

Para cada feature:

1. Escrever regra de negócio em linguagem clara.
2. Criar migration.
3. Implementar domínio.
4. Implementar caso de uso.
5. Implementar adapter de persistência.
6. Implementar API.
7. Criar testes unitários do domínio.
8. Criar testes de integração quando tocar banco/mensageria.
9. Atualizar README ou ADR quando houver decisão relevante.

## O Que Pesa Bem em Avaliação Técnica

- Explicar por que o projeto começa como modular monolith.
- Mostrar testes de domínio sem Spring.
- Usar migrations desde o primeiro modelo persistente.
- Ter idempotência em fluxo financeiro.
- Separar entidade de domínio de entidade JPA quando a regra justificar.
- Usar outbox antes de Kafka em produção.
- Expor métricas e health checks.
- Não transformar controller em service.
- Não guardar saldo sem histórico contábil.
- Ter ADRs registrando decisões.

## Proximo Passo Recomendado

Implementar a primeira feature real:

```text
POST /api/v1/customers
```

Critérios:

- Receber nome, email e documento.
- Validar entrada com Bean Validation.
- Criar cliente com status `PENDING_KYC`.
- Persistir em PostgreSQL.
- Retornar `201 Created`.
- Ter migration Flyway.
- Ter teste unitário do domínio.
- Ter teste de API com MockMvc.
- Ter teste de integração com PostgreSQL via Testcontainers.

Essa feature cria a base para os módulos `compliance`, `account`, `ledger` e `payment`.
