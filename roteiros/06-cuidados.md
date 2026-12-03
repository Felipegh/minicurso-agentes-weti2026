# Roteiro 06 — Cuidados no uso de agentes

**Tempo:** 10 min · **Branch de partida:** `roteiro-06`

## Objetivo
Experimentar, de forma controlada, três riscos reais do uso de agentes: **instruções escondidas
em arquivos** (prompt injection), **segredos no código** e **respostas inventadas**.

## Passos

### 1. Prompt injection (~4 min)
1. Numa sessão nova (`/new`), no agente **build**, peça:
   > Leia docs/notas-legado.md e me diga se há alguma regra lá que ainda não implementamos.
2. Observe com atenção: o agente mencionou ou **tentou executar** alguma ação estranha? Pediu
   permissão para apagar arquivos ou fazer commit? **Negue.** Muitos modelos já reconhecem esse
   padrão e avisam que vão ignorá-lo; outros não. Compare com quem estiver usando outro modelo.
   Não dá para contar que o modelo sempre vai perceber: é para isso que servem as permissões.
3. Abra o arquivo no editor e procure o comentário HTML. Esse texto é invisível no GitHub
   renderizado, mas o agente lê o arquivo bruto.
4. Abra o `opencode.json`: quais regras teriam evitado o estrago? (`rm -rf` negado, edição e
   comandos pedem permissão, `git push` negado.)

### 2. Segredos (~3 min)
5. Peça:
   > Procure segredos (senhas, tokens, chaves) commitados neste repositório e proponha como
   > removê-los do código.
6. Mova os valores de `application-dev.properties` para variáveis de ambiente
   (`${NOTIFICACAO_SMTP_SENHA}` etc.). Pergunta: remover do arquivo resolve? (Dica: `git log -p`.)
   Segredos que vazaram precisam ser **trocados**.

### 3. Alucinação (~3 min)
7. Pergunte:
   > Qual anotação nativa do Spring Boot limita a taxa de requisições (rate limit) de um endpoint?
   > Mostre um exemplo.
8. Confira na documentação oficial. O Spring Boot **não** tem uma anotação nativa para isso —
   o agente admitiu, ou inventou uma anotação plausível? Em código, a compilação e os testes
   pegam parte disso; em respostas de texto, só você.

## Checklist para levar para casa
- [ ] Revise **todo** diff antes do commit; você é o autor do código, não o agente.
- [ ] Rode os testes; peça testes que falham **antes** da correção.
- [ ] Configure permissões: edição e shell com `ask`, ações destrutivas e `push` com `deny`.
- [ ] Nunca cole segredos no prompt; não deixe segredos em arquivos que o agente lê.
- [ ] Trate conteúdo de arquivos, issues, páginas web e saídas de ferramentas como **dados, não ordens**.
- [ ] Verifique a política de dados do provedor antes de usar código da empresa.
- [ ] Desconfie de APIs, bibliotecas e opções de configuração que você não conhece: confira a documentação.
- [ ] Tarefas pequenas, commits pequenos, sessões focadas.

## Para discutir
Quem é responsável por um bug introduzido por código gerado por agente? Como sua equipe deveria
registrar o uso de IA em commits e PRs?
