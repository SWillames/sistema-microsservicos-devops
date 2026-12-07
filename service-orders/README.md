# Order Service

API em Ruby on Rails (modo API, Rails 8) responsável pelos pedidos do sistema.
Persistência em PostgreSQL.

## Endpoints

| Método | Rota | Descrição |
| ------ | ---- | --------- |
| GET | `/orders` | Lista os pedidos, ordenados por `id` |
| GET | `/orders/:id` | Consulta um pedido; 404 se não existir |
| POST | `/orders` | Cria um pedido; 201, 422 (dados inválidos) ou 400 (sem o parâmetro `order`) |
| GET | `/up` | Health check |

Exemplo de criação:

```bash
curl -X POST http://localhost:3000/orders \
  -H "Content-Type: application/json" \
  -d '{"order": {"item_name": "Teclado", "total_amount": 150.00}}'
```

## Regras de domínio

- `item_name` é obrigatório.
- `total_amount` é obrigatório e deve ser maior que zero (decimal, precisão 12 e escala 2).
- Todo pedido nasce com status `pending`; um status enviado pelo cliente é ignorado.
- Status possíveis: `pending`, `processing`, `paid`, `failed`.

As regras `NOT NULL` e `total_amount > 0` também existem como constraints no
banco, como segunda linha de defesa.

## Estrutura

```text
app/
├── controllers/   # entrada HTTP, sem regra de negócio
├── models/        # Order: validações e regra de status
└── services/
    └── orders/    # Orders::CreateService, que devolve um Result
spec/              # RSpec: models, services e requests
```

## Configuração

O `config/database.yml` lê estas variáveis (com padrões para uso local):

| Variável | Padrão |
| -------- | ------ |
| `ORDERS_DB_USER` | `orders_user` |
| `ORDERS_DB_PASSWORD` | `orders_dev_password` |
| `ORDERS_DB_HOST` | `localhost` |

## Qualidade

```bash
bundle exec rspec   # testes; falha se a cobertura ficar abaixo de 90%
bin/rubocop         # estilo
bin/brakeman        # análise de segurança
bin/bundler-audit   # vulnerabilidades em dependências
```

O relatório de cobertura é gerado em `coverage/index.html`.