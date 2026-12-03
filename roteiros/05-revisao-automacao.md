# Roteiro 05 — Revisão e automação

**Tempo:** 30 min · **Branch de partida:** `roteiro-05`

## Objetivo
Usar o agente como **revisor** de código e transformar tarefas repetitivas em **comandos e agentes
customizados** do OpenCode, versionados no repositório para toda a equipe.

## Conceitos
- **Comando customizado:** um prompt reutilizável em `.opencode/commands/<nome>.md`, chamado com `/<nome>`.
  Pode injetar a saída de comandos de shell com `` !`comando` `` e receber argumentos (`$ARGUMENTS`).
- **Agente customizado:** um agente com instruções e **permissões próprias** em `.opencode/agents/<nome>.md`.
  Um revisor não precisa (e não deve) poder editar arquivos.

## Passos

### Parte 1 — Um "PR" para revisar (~5 min)
1. Um colega enviou uma mudança. Aplique-a numa branch nova:
   ```bash
   git switch -c revisao-relatorio
   git apply roteiros/material/pr-relatorio.patch
   git add -A && git commit -m "feat: relatório de inscrições por instituição"
   ```
2. Leia o diff você mesmo primeiro (`git show`) e anote o que encontrou.

### Parte 2 — Comando `/revisar` (~10 min)
3. Crie `.opencode/commands/revisar.md` (à mão ou pedindo ao agente):
   ```markdown
   ---
   description: Revisa um diff (padrão: alterações não commitadas)
   agent: revisor
   ---
   Revise as alterações abaixo deste projeto. Procure, em ordem de prioridade:
   bugs, problemas de segurança, dados pessoais expostos, falta de testes, desvios das
   convenções do AGENTS.md. Para cada achado: severidade, arquivo:linha, problema e sugestão.
   Se não houver problemas relevantes, diga isso. Não invente achados.

   Resumo:
   !`git diff --stat $ARGUMENTS`

   Diff:
   !`git diff $ARGUMENTS`
   ```
4. Crie o agente revisor somente leitura em `.opencode/agents/revisor.md`:
   ```markdown
   ---
   description: Revisor de código que não altera arquivos
   mode: subagent
   permission:
     edit: deny
     webfetch: deny
     bash:
       "*": deny
       "git diff*": allow
       "git log*": allow
       "git show*": allow
   ---
   Você é um revisor de código experiente em Java e Spring Boot. Seja específico e objetivo,
   cite arquivo e linha e diferencie problemas reais de preferências de estilo.
   ```
5. Reinicie o OpenCode (para carregar os arquivos novos) e rode:
   ```
   /revisar HEAD~1
   ```
6. Compare os achados do agente com a sua lista do passo 2. Ele achou algo que você não viu?
   Apontou algo que **não** é problema?

### Parte 3 — Corrigir e abrir o PR (~15 min)
7. No agente **build**, corrija os achados relevantes (com testes). Rode `/revisar HEAD~1` de novo.
8. Envie para o **seu fork** — repare que o `opencode.json` **proíbe** o agente de dar `git push`;
   essa ação é sua:
   ```bash
   git push -u origin revisao-relatorio
   ```
9. No GitHub, abra um Pull Request **no seu fork** (base: `main` do seu fork). Ative o GitHub
   Actions na aba *Actions* se for pedido, e acompanhe o CI (`.github/workflows/ci.yml`) rodar os testes.
10. Faça commit dos arquivos em `.opencode/` — agora toda a equipe tem o mesmo revisor.

> ⚠️ **Cuidado:** a revisão do agente **complementa** a revisão humana, não a substitui.
> Ele não sabe o contexto de negócio (ex.: *pode* mostrar e-mails num relatório?).

> ⚠️ **Cuidado:** os blocos `` !`...` `` de um comando rodam **fora** do sistema de permissões do
> agente. Revise comandos customizados de terceiros antes de usá-los.

## ✅ Como verificar
- `/revisar` funciona e o agente `revisor` **não consegue** editar arquivos (peça e veja a recusa).
- PR aberto no seu fork com o CI verde.

## 🚀 Desafio extra
Crie um comando `/testar` que rode `./mvnw -q test` e, se algo falhar, explique a causa provável
de cada falha **sem corrigir**. Dica: `` !`./mvnw -q test 2>&1 | tail -50` ``.

## Para discutir
Que outras tarefas da sua equipe virariam bons comandos? (release notes, checklist de PR, ...)
