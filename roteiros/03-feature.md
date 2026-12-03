# Roteiro 03 — Nova funcionalidade: lista de espera

**Tempo:** 40 min · **Branch de partida:** `roteiro-03`

## Objetivo
Implementar uma funcionalidade a partir de uma especificação, **planejando antes de construir**.

## Conceitos
- **Especificação como prompt:** quanto mais clara a spec (regras, exemplos, casos de borda), menos o agente inventa.
- **Plan → revisar → build:** no agente **plan**, peça um plano; critique-o; só então implemente no **build**.
- **Tarefas grandes em passos:** peça uma etapa de cada vez e rode os testes entre elas.

## Especificação: lista de espera

Hoje, quando uma atividade lota, a inscrição é recusada. Queremos uma **lista de espera**:

1. Ao se inscrever em atividade **lotada**, a inscrição é criada com status `LISTA_ESPERA`
   (HTTP 201). A resposta inclui `posicaoNaFila` (1 = próximo a ser chamado).
2. Ao **cancelar** uma inscrição `CONFIRMADA`, a inscrição `LISTA_ESPERA` mais antiga daquela
   atividade passa automaticamente a `CONFIRMADA`, e o participante é notificado.
3. Cancelar uma inscrição `LISTA_ESPERA` apenas a cancela (ninguém é promovido).
4. Inscrições em lista de espera **não** contam para o limite de inscrições do participante nem
   para o choque de horário. As validações de limite e de choque continuam sendo feitas no
   momento da inscrição, considerando só as inscrições confirmadas. Na promoção, essas regras
   **não** são revalidadas (fora do escopo).
5. Um participante não pode estar duas vezes na mesma atividade (confirmado ou em espera).
6. Novo endpoint `GET /api/atividades/{id}/lista-espera`: lista em ordem de chegada, com
   `posicao`, `participanteId`, `nome` e `dataHora`.

**Exemplo:** a *Oficina de Git* (atividade 2) tem 2 vagas. Participantes 1 e 2 se inscrevem
(confirmados). O participante 3 entra na lista de espera, posição 1. O participante 1 cancela →
o 3 passa a confirmado e a lista de espera fica vazia.

## Passos
1. No agente **plan** (`Tab`), cole a especificação inteira e peça:
   > Proponha um plano de implementação: arquivos a alterar, mudanças no modelo, endpoints e
   > os testes que provam cada regra da especificação. Não escreva código ainda.
2. **Critique o plano.** Perguntas para fazer ao agente (ou a você mesmo):
   - Cada regra (1–6) tem pelo menos um teste?
   - O que acontece com o cálculo de vagas restantes?
   - Como garantir a ordem "mais antiga primeiro"?
3. Mude para **build** e implemente **em etapas**, rodando `./mvnw test` ao final de cada uma:
   1. modelo (`StatusInscricao.LISTA_ESPERA`) + regra 1 + testes;
   2. promoção no cancelamento (regras 2 e 3) + testes;
   3. endpoint da lista de espera (regra 6) + teste com MockMvc.
4. Teste manualmente o exemplo da especificação com `curl`.
5. Atualize `docs/ARQUITETURA.md` e o `AGENTS.md` se necessário. Commit.

> ⚠️ **Cuidado:** o agente pode "completar" a spec com coisas que você não pediu (paginação,
> e-mail real, novo campo no banco...). Escopo extra é código extra para revisar e manter.

> ⚠️ **Cuidado:** o teste do Bug #1 (roteiro 02) espera que a 3ª inscrição na oficina seja
> **recusada**. Com a lista de espera, ela passa a ser aceita como `LISTA_ESPERA`. Aqui mudar o
> teste é correto, porque a especificação mudou o comportamento. Confira se o agente mudou
> **só** o que a spec exige.

> ⚠️ **Cuidado:** se a sessão ficar longa e o agente começar a "esquecer" decisões, use
> `/compact` ou abra uma sessão nova com um resumo do que já foi feito.

## ✅ Como verificar
- Todas as regras 1–6 têm testes e `./mvnw test` está verde.
- Os testes dos roteiros anteriores continuam passando.
- O exemplo da especificação funciona via `curl`.

## 🚀 Desafio extra
Adicione a regra: "a lista de espera tem no máximo 10 pessoas; a 11ª inscrição é recusada com 422".
Escreva a spec da regra antes, como se fosse para outra pessoa.

## Para discutir
Quanto tempo você gastou especificando × revisando? Compensou começar pelo plano?
