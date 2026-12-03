# Cronograma do instrutor (13:00–17:00)

| Horário | Bloco | O que fazer | Material |
|---|---|---|---|
| 13:00–13:20 | **Abertura** (exposição) | O que é um agente de codificação; ciclo ferramenta→observação; OpenCode; plan × build; contexto e AGENTS.md | `slides/01-abertura.md` |
| 13:20–13:35 | **R00 Setup** | Todos com `./mvnw test` verde e um modelo respondendo. Circule pela sala resolvendo provedor/rate limit | `roteiros/00-setup.md` |
| 13:35–14:10 | **R01 Explorar e documentar** | **Demo ao vivo (5 min):** pergunta "explique o fluxo do POST /api/inscricoes" e `/init`. Depois prática | `roteiros/01-...` |
| 14:10–14:50 | **R02 Bugs e testes** | **Demo (3 min):** pedir o teste vermelho do Bug #1 *sem* corrigir. Reforçar: ler o diff dos testes | `roteiros/02-...` |
| 14:50–15:00 | Intervalo | Quem atrasou: `git switch roteiro-03` | |
| 15:00–15:10 | **Planejar antes de construir** (exposição) | Spec como prompt; plan → critique → build; tarefas em etapas; `/compact` | `slides/02-planejar.md` |
| 15:10–15:50 | **R03 Lista de espera** | Circule pedindo para ver o **plano** antes do código | `roteiros/03-...` |
| 15:50–16:15 | **R04 Refatoração** | Lembrar: um commit por passo; testes não mudam | `roteiros/04-...` |
| 16:15–16:45 | **R05 Revisão e automação** | **Demo (5 min):** criar `/revisar` e o agente `revisor` ao vivo | `roteiros/05-...` |
| 16:45–16:55 | **R06 Cuidados** | Fazer junto com a turma, no projetor | `slides/03-cuidados.md`, `roteiros/06-...` |
| 16:55–17:00 | **Fechamento** | Perguntas de discussão; lembrar `opencode auth logout` nas máquinas do lab | `slides/04-fechamento.md` |

## Pontos de atenção
- **Modelos gratuitos somem:** confira na véspera com `opencode models opencode --refresh | grep free`
  e teste um deles da rede do laboratório.
- **Rate limit:** a turma inteira sai pelo mesmo IP. Tenha 2–3 provedores combinados e oriente
  a troca com `/models` logo no R00. Se o OpenCode Zen saturar, distribua a turma entre provedores.
- **Ritmo:** se a maioria atrasar, encurte o R04 (fazer só os passos 1–3) e mantenha R05 e R06,
  que trazem os temas de boas práticas.
- **Turma mista:** quem já usa agentes vai direto para os desafios extras; peça que ajudem os vizinhos.
- **Modelos gratuitos variam:** respostas diferentes entre participantes são esperadas e rendem
  boas discussões. O critério é sempre: os testes passam? o diff faz sentido?

## Perguntas de discussão (escolha 2–3 no fechamento)
1. Em que tarefas o agente economizou mais tempo? Em quais atrapalhou?
2. Quanto tempo você gastou revisando o que o agente fez? Isso muda com a prática?
3. O que entra num AGENTS.md da sua equipe?
4. Quem responde por um bug introduzido por código gerado por IA?
5. Que dados da sua empresa você **não** enviaria para um modelo gratuito?

## Gabarito
A branch `gabarito` tem um commit por roteiro (`gabarito(rN): ...`). Para mostrar a solução de um
roteiro no projetor: `git show <commit>` ou `git diff roteiro-03 roteiro-04`.
