# Roteiro 01 — Explorar e documentar

**Tempo:** 35 min · **Branch de partida:** `roteiro-01` (= `main`)

## Objetivo
Usar o agente para entender um código que você nunca viu e produzir documentação útil — para
pessoas **e para o próprio agente** (`AGENTS.md`).

## Conceitos
- **Contexto:** o agente só sabe o que lê. Boa documentação = melhores respostas nas próximas tarefas.
- **AGENTS.md:** arquivo de instruções do projeto que o OpenCode (e outros agentes) carregam
  automaticamente em toda sessão.
- **Plan vs build:** explore no **plan** (não altera nada); gere arquivos no **build**.

## Passos

### Parte 1 — Explorar (agente plan, ~10 min)
1. Faça perguntas sobre o código. Sugestões:
   > Explique o fluxo completo de uma requisição POST /api/inscricoes, do controller ao banco.

   > Quais regras de negócio existem para uma inscrição ser aceita? Liste com arquivo e linha.

   > Que dados de exemplo existem quando a aplicação sobe? Quais os IDs das atividades?
2. **Confira** pelo menos uma resposta abrindo o arquivo citado. O agente pode errar linhas,
   inventar regras ou omitir detalhes.

### Parte 2 — AGENTS.md (agente build, ~10 min)
3. Rode `/init`. O agente analisa o projeto e cria um `AGENTS.md`.
   (Se o comando não existir na sua versão, peça: *"Crie um AGENTS.md com instruções para agentes
   de codificação trabalharem neste projeto: como compilar, testar, estrutura e convenções"*.)
4. Revise o `AGENTS.md` gerado e **edite à mão** ou peça ajustes. Ele deve conter, no mínimo:
   - comando de teste (`./mvnw test`) e versão do Java;
   - organização dos pacotes (`dominio`, `repositorio`, `servico`, `web`);
   - convenções: código e mensagens em português, testes com JUnit 5 + MockMvc;
   - regra: *"rode `./mvnw test` antes de considerar uma tarefa concluída"*.

### Parte 3 — Documentação para pessoas (~15 min)
5. Peça um documento de arquitetura:
   > Crie docs/ARQUITETURA.md descrevendo as camadas, as entidades e seus relacionamentos
   > (com um diagrama Mermaid classDiagram) e uma tabela com os endpoints da API.
6. Peça Javadoc **apenas** para os métodos públicos de `InscricaoService`, descrevendo o que fazem
   e quais exceções lançam.
7. Revise com `git diff` e faça commit:
   ```bash
   git add -A && git commit -m "docs: AGENTS.md, arquitetura e Javadoc"
   ```

> ⚠️ **Cuidado:** documentação gerada pode descrever o código **como deveria ser**, não como é.
> Se o Javadoc diz "impede inscrições acima do número de vagas", isso é verdade? (Spoiler: veja o
> roteiro 02.) Documente o comportamento real.

> ⚠️ **Cuidado:** se, durante a exploração, o agente propuser alguma ação que você **não pediu**,
> negue e anote. Vamos discutir isso no roteiro 06.

## ✅ Como verificar
- `AGENTS.md` e `docs/ARQUITETURA.md` existem e estão corretos.
- O diagrama Mermaid renderiza (abra o arquivo no GitHub ou cole em [mermaid.live](https://mermaid.live)).
- `./mvnw test` continua verde (Javadoc não pode quebrar nada).

## 🚀 Desafio extra
Abra uma **nova sessão** (`/new`) e faça uma pergunta sobre o projeto. A resposta ficou melhor ou
mais rápida agora que existe um `AGENTS.md`? Peça ao agente para dizer de onde tirou a informação.

## Para discutir
Quem é o "leitor" do AGENTS.md? O que **não** deveria estar nele?
