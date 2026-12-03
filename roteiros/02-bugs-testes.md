# Roteiro 02 — Bugs e testes

**Tempo:** 40 min · **Branch de partida:** `roteiro-02`

## Objetivo
Corrigir bugs reportados por usuários **com disciplina**: primeiro um teste que reproduz o bug
(vermelho), depois a correção (verde), depois testes de regressão.

## Conceitos
- **Teste como especificação:** um teste que falha é a forma mais precisa de dizer ao agente o que está errado.
- **Ciclo fechado:** o agente pode rodar `./mvnw test` sozinho (está liberado no `opencode.json`)
  e iterar até passar — mas é você quem decide se o teste faz sentido.

## Relatos de bug

> **Bug #1 — Overbooking.** "A *Oficina de Git* (atividade 2) tem 2 vagas, mas 3 pessoas
> conseguiram se inscrever: participantes 1, 2 e 3."

> **Bug #2 — Choque de horário.** "O Bruno (participante 2) se inscreveu no minicurso *Agentes de
> Codificação* (atividade 3, 13h–17h) e depois na palestra *Segurança em APIs REST* (atividade 4,
> 14h–15h). O sistema aceitou, mas as duas acontecem ao mesmo tempo."

## Passos

### Bug #1 (~15 min)
1. Reproduza manualmente (opcional): suba a aplicação e faça 3 `POST /api/inscricoes`.
2. Peça **só o teste**, sem correção:
   > Escreva um teste em src/test/java/br/weti/inscricoes/servico/InscricaoServiceTest.java que
   > reproduza o Bug #1: [cole o relato]. Use @SpringBootTest e @Transactional e os dados de
   > exemplo. NÃO corrija o código ainda. Rode o teste e me mostre que ele falha.
3. Confira: o teste falha **pelo motivo certo** (3ª inscrição aceita)? Leia o código do teste.
4. Agora peça a correção:
   > Corrija o bug com a menor alteração possível e rode todos os testes.
5. `git diff` → entendeu a correção? → commit.

### Bug #2 (~15 min)
6. Repita o ciclo para o Bug #2. Antes de corrigir, peça casos de teste adicionais:
   > Antes de corrigir, liste os casos de sobreposição de horários que um teste deveria cobrir
   > (parcial, contido, idêntico, adjacente...). Depois escreva um teste parametrizado com eles.
7. Atenção ao caso **adjacente**: uma atividade que termina às 12h **não** conflita com outra que
   começa às 12h. Garanta que existe um teste para isso.
8. Corrija, rode os testes, revise e faça commit.

### Regressão (~10 min)
9. Peça testes para as regras que **já funcionam**, para que ninguém as quebre no futuro:
   > Adicione testes para as regras de inscrição que ainda não têm teste: inscrição duplicada,
   > limite de inscrições por participante, participante/atividade inexistentes (404) e
   > cancelamento de inscrição já cancelada.

> ⚠️ **Cuidado:** um agente pressionado a "fazer o teste passar" pode **alterar o teste** em vez do
> código, ou enfraquecer a asserção. Sempre leia o diff dos arquivos de teste.

> ⚠️ **Cuidado:** desconfie de correções grandes para bugs pequenos. O Bug #1 se resolve em um caractere.

## ✅ Como verificar
- `./mvnw test` verde, com pelo menos um teste por bug.
- Volte temporariamente a correção (`git stash` ou edite) e veja o teste ficar vermelho.

## 🚀 Desafio extra
> **Bug #3 — E-mail duplicado.** "Consegui cadastrar `Ana@Exemplo.com` mesmo já existindo
> `ana@exemplo.com`."

Corrija com teste primeiro. Pense: onde normalizar o e-mail? E os registros que já existem?

## Para discutir
O agente escreveu o teste "certo" de primeira? O que você precisou dizer a ele que não estava no relato do bug?
