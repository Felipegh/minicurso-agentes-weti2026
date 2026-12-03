# Roteiro 04 — Refatoração

**Tempo:** 25 min · **Branch de partida:** `roteiro-04`

## Objetivo
Melhorar o design de `InscricaoService` **sem mudar o comportamento**, usando os testes como rede de segurança.

## Conceitos
- **Refatorar = mudar a estrutura, não o comportamento.** Os testes existentes não devem mudar.
- **Passos pequenos e verificáveis:** um commit por refatoração; se algo der errado, `/undo` ou `git restore`.

## Passos
1. No agente **plan**, peça um diagnóstico:
   > Analise InscricaoService e liste os problemas de design (responsabilidades misturadas,
   > números mágicos, condicionais por tipo, etc.). Para cada um, proponha uma refatoração e
   > diga qual risco ela tem. Não altere código.
2. Escolha e aplique, **uma por vez** (agente build), rodando `./mvnw test` após cada uma:
   1. Substituir o número mágico do limite de inscrições por uma constante nomeada.
   2. Mover o cálculo de carga horária para o próprio enum `TipoAtividade` (ou uma classe dedicada).
   3. Extrair a notificação para uma interface `Notificador` com implementação `NotificadorConsole`.
   4. Extrair as validações para um `ValidadorInscricao`.
   5. Trocar o `Map<String, Object>` da resposta por um `record InscricaoResposta`
      — **o JSON da API não pode mudar**.
3. Faça um commit por passo. Ao final, compare:
   ```bash
   git diff --stat roteiro-04
   ```

> ⚠️ **Cuidado:** se um teste precisou ser alterado, pergunte-se por quê. Mudança de assinatura
> interna é aceitável; mudança no que o teste **verifica** indica mudança de comportamento.

> ⚠️ **Cuidado:** agentes adoram "aproveitar para melhorar" outras coisas no caminho. Peça
> explicitamente: *"altere apenas o necessário para esta refatoração"*.

## ✅ Como verificar
- `./mvnw test` verde após **cada** passo.
- `InscricaoService` ficou menor e cada classe nova tem uma responsabilidade clara.
- A resposta de `POST /api/inscricoes` tem exatamente os mesmos campos de antes.

## 🚀 Desafio extra
Escreva testes **unitários** (sem Spring, sem banco) para o cálculo de carga horária e para o
`ValidadorInscricao`. Compare o tempo de execução com os testes `@SpringBootTest`.

## Para discutir
Você teria coragem de fazer essa refatoração sem os testes do roteiro 02?
