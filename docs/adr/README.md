# Registros de Decisão de Arquitetura (ADRs)

Este diretório guarda as decisões de arquitetura do laboratório, uma por arquivo.
Cada ADR explica **o problema**, **a decisão** e **o que ela custa**, para que
a decisão possa ser revisitada no futuro com o mesmo contexto.

## Índice

| # | Título | Status |
|---|--------|--------|
| [001](001-estrategia-monorepo.md) | Adoção de monorepo para a jornada prática | Aceito |
| [002](002-contrato-order-payment.md) | Contrato de integração entre Order Service e Payment Service | Aceito |

## Formato

Cada ADR segue a mesma estrutura:

- **Status**: Proposto, Aceito, Rejeitado ou Substituído por ADR-NNN.
- **Contexto**: o problema e as restrições que levaram à decisão.
- **Decisão**: o que foi decidido.
- **Consequências**: o que melhora e o que passa a custar.

## Como adicionar um ADR

1. Copie o próximo número livre, com o título em minúsculas e hífens:
   `NNN-titulo-curto.md`.
2. Comece com o status `Proposto` e mude para `Aceito` quando a decisão for fechada.
3. Acrescente uma linha na tabela do índice acima.
4. Um ADR aceito não se reescreve. Se a decisão mudar, crie um novo ADR e marque
   o antigo como `Substituído por ADR-NNN`.
