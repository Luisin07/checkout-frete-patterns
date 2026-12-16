# Checkout & Frete — Padrões de Projeto com Spring Boot

![CI](https://github.com/Luisin07/checkout-frete-patterns/actions/workflows/ci.yml/badge.svg)

API REST de **checkout de e-commerce com cálculo de frete multi-transportadora**, construída para aplicar padrões de projeto (GoF) em um problema real, e não em exemplos de livro.

O cenário: uma loja precisa oferecer várias modalidades de frete (Correios, transportadora com API legada, retirada na loja), validar o pedido antes de fechar e disparar ações pós-venda (e-mail, baixa de estoque) sem acoplar tudo num único service gigante.

## Stack

- Java 21
- Spring Boot 3.4 (Web, Validation)
- JUnit 5, AssertJ, MockMvc
- Persistência em memória (foco nos padrões, não em infraestrutura)

## Padrões aplicados

| Padrão | Onde | Problema que resolve |
|---|---|---|
| **Strategy** | `frete/FreteStrategy` + `CorreiosPacStrategy`, `CorreiosSedexStrategy`, `RetiradaLojaStrategy` | Cada modalidade de frete tem regra própria. Nova transportadora = nova classe, zero `if/else` no service. |
| **Template Method** | `frete/TabelaCorreios` | PAC e SEDEX compartilham o algoritmo (base + peso + fator regional); só os parâmetros mudam. |
| **Adapter** | `frete/TransportadoraExpressaAdapter` | A API "legada" da transportadora recebe gramas, devolve centavos e prazo em texto. O adapter traduz isso para a interface `FreteStrategy`. |
| **Chain of Responsibility** | `validacao/ValidadorPedido` + validadores | Validações encadeadas (carrinho → CEP → peso). Adicionar ou reordenar regras não mexe no checkout. |
| **Facade** | `checkout/CheckoutFacade` | Um ponto de entrada simples para um fluxo com várias etapas: validar, cotar, totalizar, salvar e notificar. |
| **Observer** | `evento/PedidoFinalizadoEvent` + listeners | Após o pedido, e-mail e estoque reagem ao evento. O checkout não conhece quem está ouvindo. |
| **Builder** | `domain/Pedido.Builder` | Monta um `Pedido` imutável com itens de forma legível. |
| **Singleton** | Beans do Spring (`@Service`, `@Component`, `@Repository`) | Uma única instância gerenciada pelo container, sem o anti-padrão do `getInstance()` estático. |

### Fluxo do checkout

```mermaid
sequenceDiagram
    participant C as Cliente
    participant API as CheckoutController
    participant F as CheckoutFacade
    participant V as Cadeia de Validação
    participant S as FreteService (Strategy)
    participant R as PedidoRepository
    participant E as Listeners (Observer)

    C->>API: POST /api/pedidos
    API->>F: finalizar(pedido, "SEDEX")
    F->>V: validar(pedido)
    V-->>F: ok (ou exceção 422)
    F->>S: cotar(pedido, "SEDEX")
    S-->>F: CotacaoFrete
    F->>R: salvar(pedidoFinalizado)
    F->>E: publishEvent(PedidoFinalizadoEvent)
    E-->>E: e-mail + baixa de estoque
    F-->>API: PedidoFinalizado
    API-->>C: 201 Created
```

### Estrutura

```mermaid
classDiagram
    class FreteStrategy {
        <<interface>>
        +codigo() String
        +atende(Pedido) boolean
        +cotar(Pedido) CotacaoFrete
    }
    class TabelaCorreios {
        <<abstract>>
    }
    FreteStrategy <|.. TabelaCorreios
    TabelaCorreios <|-- CorreiosPacStrategy
    TabelaCorreios <|-- CorreiosSedexStrategy
    FreteStrategy <|.. RetiradaLojaStrategy
    FreteStrategy <|.. TransportadoraExpressaAdapter
    TransportadoraExpressaAdapter --> TransportadoraExpressaClient : adapta

    class ValidadorPedido {
        <<abstract>>
        +entaoValidar(ValidadorPedido)
        +validar(Pedido)
    }
    ValidadorPedido <|-- CarrinhoNaoVazioValidador
    ValidadorPedido <|-- CepValidador
    ValidadorPedido <|-- PesoMaximoValidador

    CheckoutFacade --> ValidadorPedido
    CheckoutFacade --> FreteService
    FreteService --> FreteStrategy
```

## Regras de negócio (fictícias)

| Modalidade | Regra | Prazo |
|---|---|---|
| PAC | R$ 18,00 + R$ 4,00/kg; ×1,4 fora de SP | 8 dias (+2 fora de SP) |
| SEDEX | R$ 28,00 + R$ 7,00/kg; ×1,4 fora de SP | 3 dias (+2 fora de SP) |
| Expressa | R$ 22,00 + R$ 3,50 por kg cheio; sem cobertura em CEPs 6xxxx e 7xxxx | 5 dias |
| Retirada | Grátis, apenas capital de SP (CEP 01000 a 05999) | 1 dia |

Limite de peso por pedido: 30 kg (configurável em `application.properties`).

## Como rodar

```bash
mvn spring-boot:run
```

### Simular frete

```bash
curl -X POST http://localhost:8080/api/fretes/simulacao \
  -H "Content-Type: application/json" \
  -d '{
    "cliente": "ana@email.com",
    "cep": "01310-100",
    "itens": [
      {"sku": "CAM-01", "descricao": "Camiseta", "quantidade": 2, "precoUnitario": 79.90, "pesoKg": 0.3}
    ]
  }'
```

Resposta (ordenada pelo menor preço):

```json
[
  {"codigo": "RETIRADA", "servico": "Retirada na loja (São Paulo)", "valor": 0.00, "prazoDias": 1},
  {"codigo": "PAC", "servico": "Correios PAC", "valor": 20.40, "prazoDias": 8},
  {"codigo": "EXPRESSA", "servico": "Transportadora Expressa", "valor": 22.00, "prazoDias": 5},
  {"codigo": "SEDEX", "servico": "Correios SEDEX", "valor": 32.20, "prazoDias": 3}
]
```

### Finalizar pedido

Mesmo corpo, com `"frete": "SEDEX"`:

```bash
curl -X POST http://localhost:8080/api/pedidos -H "Content-Type: application/json" -d '{ ..., "frete": "SEDEX" }'
```

Retorna `201` com subtotal, frete e total. No console aparecem os logs dos observers:

```
[NOTIFICACAO] E-mail de confirmação enviado para ana@email.com - pedido #1 - total R$ 192.00
[ESTOQUE] Baixa de 2 unidade(s) do SKU CAM-01
```

### Consultar pedido

```bash
curl http://localhost:8080/api/pedidos/1
```

### Erros

| Situação | Status |
|---|---|
| Payload inválido (campo vazio, quantidade 0) | 400 |
| Regra de negócio (CEP inválido, peso excedido, frete inexistente ou sem cobertura) | 422 (`ProblemDetail`) |

## Testes

```bash
mvn test
```

- `FreteServiceTest`: Strategy, Template Method e Adapter (valores, ordenação, cobertura regional)
- `ValidacaoChainTest`: cada elo da corrente interrompendo no ponto certo
- `CheckoutApiTest`: fluxo completo via HTTP, incluindo a publicação do evento (Observer)

Os testes também rodam automaticamente a cada push via **GitHub Actions** (`.github/workflows/ci.yml`).

## Como estender

- **Nova transportadora:** criar uma classe `@Component` que implemente `FreteStrategy`. O `FreteService` a encontra sozinho, sem nenhuma outra alteração.
- **Nova validação:** estender `ValidadorPedido` e encaixar em `ValidacaoConfig`.
- **Nova ação pós-venda:** criar um `@EventListener` para `PedidoFinalizadoEvent`.

## Próximos passos

- [ ] Integrar ViaCEP para validar CEP real (com Adapter + cache)
- [ ] Decorator para frete grátis acima de um valor de carrinho
- [ ] Persistência com Spring Data JPA + H2/PostgreSQL
- [ ] Documentação OpenAPI/Swagger
- [ ] Listeners assíncronos (`@Async`) para não travar o checkout
