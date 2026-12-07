# Sistema microsservicos devops

Laboratório prático para estudo de arquitetura de microsserviços, DevOps,
comunicação entre serviços e resiliência.

O projeto evolui de forma incremental. Novos serviços, padrões e componentes
de infraestrutura são adicionados conforme surgem necessidades que justifiquem
seu uso.

## Estrutura do projeto

Este projeto utiliza uma estrutura de monorepo, mantendo os serviços,
infraestrutura e documentação no mesmo repositório.

```text
sistema-microsservicos-devops/
├── .github/
│   └── workflows/
│       └── ci.yml
├── docs/
│   └── adr/
│       ├── README.md
│       └── 001-estrategia-monorepo.md
├── service-orders/
├── .env.example
├── docker-compose.yml
└── README.md
```

A decisão pela utilização de monorepo está documentada nos
[ADRs](docs/adr/README.md) do projeto.

## Como rodar localmente

Pré-requisitos: Docker com Compose e a versão do Ruby indicada em
`service-orders/.ruby-version`.

```bash
cp .env.example .env          # variáveis dos bancos de dados
docker compose up -d          # sobe orders-db e payments-db

cd service-orders
bin/setup --skip-server       # instala as gems e prepara o banco
bundle exec rspec             # roda os testes
bin/dev                       # sobe a API em http://localhost:3000
```

Os valores de `.env.example` coincidem com os padrões de
`service-orders/config/database.yml`, então nenhuma outra configuração é
necessária. Detalhes do serviço em [`service-orders/README.md`](service-orders/README.md).

## Estado atual

O primeiro serviço implementado é o **Order Service**, desenvolvido como
uma API utilizando Ruby on Rails.

Atualmente o serviço possui:

- criação, listagem e consulta de pedidos por identificador;
- persistência em PostgreSQL, com constraints no banco (`NOT NULL` e
  `total_amount > 0`);
- validações das regras de domínio;
- testes automatizados com RSpec;
- cobertura de testes monitorada com SimpleCov, com mínimo de 90%.

O **Payment Service** (Java e Spring Boot) ainda não foi implementado,
embora o banco dele já exista no `docker-compose.yml`.

Os números exatos de testes e de cobertura não ficam neste arquivo, porque
mudam a cada commit. O relatório mais recente está nos artefatos da última
execução da pipeline.

## Integração Contínua

A pipeline usa GitHub Actions e é executada automaticamente em:

- pushes para a branch `main`;
- pull requests direcionados para a branch `main`.

Os jobs são independentes:

| Job | O que valida |
| --- | ------------ |
| Validar Estrutura e Infraestrutura | `docker compose config` usando o `.env.example` |
| Testar Order Service | RSpec contra um PostgreSQL real, falhando se a cobertura ficar abaixo de 90% |
| Order Service / Estilo | RuboCop (estilo omakase do Rails) |
| Order Service / Segurança | Brakeman e bundler-audit |

Os testes usam os secrets `ORDERS_DB_USER` e `ORDERS_DB_PASSWORD` do
repositório. Se algum estiver ausente, o job falha logo no início com uma
mensagem explicando o motivo.

## Próximas etapas

Entre as próximas evoluções previstas para o laboratório estão:

- definir em ADR o contrato de integração entre Order Service e Payment Service;
- implementar o Payment Service utilizando Java e Spring Boot, com banco
  próprio e jobs de CI próprios;
- iniciar a comunicação síncrona via HTTP/REST entre os serviços;
- observar o comportamento diante de falhas e latência e, a partir dos
  problemas encontrados, avaliar timeout, retry, circuit breaker e eventos;
- executar na CI apenas os serviços que foram alterados.

As decisões arquiteturais relevantes são registradas em ADRs conforme
o projeto evolui.