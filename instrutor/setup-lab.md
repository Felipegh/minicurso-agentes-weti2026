# Preparação do laboratório

Faça **na semana anterior** e repita no dia, 1h antes.

## Em cada máquina
1. JDK 21 (Temurin) no `PATH` e `JAVA_HOME` configurado.
2. git instalado.
3. OpenCode **1.19.x**: `npm install -g opencode-ai@1.19` (ou o instalador oficial).
   O plano gratuito do OpenCode Zen exige 1.18 ou mais nova. Não atualize na véspera sem
   testar: o formato do `opencode.json` está mudando nas versões novas.
   Rode `opencode models opencode --refresh` para atualizar o catálogo de modelos gratuitos.
4. Um editor (VS Code, IntelliJ) para os participantes lerem os diffs.
5. Rode o script de verificação de dentro de um clone do repositório:
   ```bash
   ./instrutor/verificar-lab.sh
   ```
   Ele também roda `./mvnw verify` uma vez, o que deixa o Maven e as dependências no cache local
   (`~/.m2`) e acelera o primeiro build dos participantes.

## Rede
- Liberar: `github.com`, `repo.maven.apache.org`, `opencode.ai` e os domínios dos provedores de
  modelo escolhidos (`openrouter.ai`, `api.githubcopilot.com`, `generativelanguage.googleapis.com`).
- Testar um modelo gratuito **da rede do laboratório** (alguns provedores bloqueiam IPs institucionais).

## Repositório
- Publique o repositório e confirme que todas as branches estão no GitHub:
  `main`, `roteiro-01`…`roteiro-06`, `gabarito`.
- Após qualquer correção nos roteiros, rode `instrutor/scripts/gerar-branches.sh --rebase --push`.

## Ao final
- Nas máquinas compartilhadas: `opencode auth logout` (ou apagar `~/.local/share/opencode/auth.json`)
  e remover os clones dos participantes.
