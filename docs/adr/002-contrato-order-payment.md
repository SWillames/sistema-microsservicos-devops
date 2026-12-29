# 2. Contrato de integração entre Order Service e Payment Service

## Status

Aceito

## Contexto

O Order Service (Ruby on Rails) guarda pedidos com os status `pending`,
`processing`, `paid` e `failed`. O Payment Service (Java / Spring Boot) guarda
pagamentos com os status `PENDING`, `APPROVED` e `REJECTED`.

Os dois serviços foram escritos com tecnologias diferentes e têm bancos
próprios. Para que o Order peça um pagamento, é preciso combinar três coisas:
como os valores trafegam, como os status de um serviço são lidos pelo outro e
o que acontece quando a mesma chamada é repetida.

O laboratório começa pela alternativa mais simples (chamada síncrona) para que
os problemas apareçam na prática. Timeout, retry, circuit breaker e eventos
serão avaliados depois, a partir do que for observado.

## Decisão

**Comunicação.** O Order chama o Payment de forma síncrona, por HTTP/REST com
JSON, em `POST /payments`. Exemplo:

```json
{ "order_id": 1, "amount": "150.00" }
```

```json
{ "id": 10, "order_id": 1, "amount": "150.00", "status": "APPROVED" }
```

**Valor.** O valor trafega como **string decimal com 2 casas** (`"150.00"`),
com ponto como separador. Nenhum dos serviços converte o valor para `float`.
No Java, o Payment lê o valor como `BigDecimal`. No Rails, o valor é decimal, mas
a serialização padrão emite `"150.0"`, então o Order precisa formatar o valor
com exatamente 2 casas antes de enviar.

Alternativas descartadas: inteiro em centavos (elimina a ambiguidade, mas
exige conversão na entrada e na saída de cada serviço) e número JSON (cada
parser pode converter para `float` e perder precisão).

**Status.** Cada serviço mantém seu próprio vocabulário, e o **Order traduz** o
status recebido do Payment:

| Payment | Order |
| ------- | ----- |
| `PENDING` | `processing` |
| `APPROVED` | `paid` |
| `REJECTED` | `failed` |

O status `pending` do pedido significa que o pagamento ainda não foi solicitado.

Alternativa descartada: vocabulário único nos dois serviços (elimina a
tradução, mas acopla os modelos e obriga a alterar os dois juntos).

**Repetição da chamada.** Nesta versão **não há proteção** contra repetição. Se
o Order repetir a chamada, por exemplo depois de um timeout, o Payment pode
criar dois pagamentos para o mesmo pedido. Esse risco é aceito de propósito:
ele deve aparecer nos experimentos de falha. Entre as mitigações a avaliar
depois estão uma constraint única por `order_id` no Payment e um cabeçalho
`Idempotency-Key`.

**Resposta de sucesso.** `POST /payments` responde `201 Created`, com o corpo
do exemplo acima: apenas `id`, `order_id`, `amount` e `status`. Um pagamento
**rejeitado** também é uma resposta de sucesso (`201`, com `"status":
"REJECTED"`). A rejeição é um resultado do negócio, não um erro de HTTP, e assim
o Order consegue distinguir "pagamento recusado" de "requisição inválida".

**Regra de aprovação (simulada).** O Payment aprova valores até **1000.00**
(inclusive) e rejeita valores acima. A regra é determinística de propósito, para
que testes e experimentos de falha sejam reproduzíveis.

**Requisição inválida.** O Payment responde `422 Unprocessable Entity` quando o
JSON é válido, mas os dados não atendem ao contrato: `order_id` falta ou não é
positivo, ou `amount` falta, não é maior que zero ou não é uma string decimal com
exatamente 2 casas ou tem mais de 10 dígitos inteiros. Por isso `"150.0"` e `"150"` são recusados. A recusa é
proposital: ela expõe cedo o erro de formatação descrito acima, em vez de aceitá-lo
em silêncio. Um corpo que não é JSON válido recebe `400 Bad Request`. O `422`
segue o que o Order Service já faz para dados inválidos.
O limite de 10 dígitos inteiros acompanha a coluna `NUMERIC(12,2)` do Payment
(o maior valor aceito é `9999999999.99`). Sem ele, um valor maior passaria pela
validação e falharia no banco com `500`.

## Consequências

- Os serviços continuam independentes: cada um evolui seu modelo, e a
  tradução de status fica concentrada no Order.
- O contrato é fácil de testar e depurar, porque tudo é uma chamada HTTP
  simples.
- O Order passa a depender da disponibilidade e da latência do Payment. Se o
  Payment estiver fora, o pedido não avança.
- A cobrança duplicada é um risco conhecido e registrado. Se o experimento de
  falhas confirmar o problema, um novo ADR deve definir a proteção e marcar
  este ponto como substituído.
- A formatação do valor com 2 casas passa a ser responsabilidade do emissor
  (o Order), e precisa de teste.
