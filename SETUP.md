# Setup

No laboratório do evento as máquinas já vêm com Java, git e OpenCode instalados. Mesmo assim,
**confira cada item** (2 minutos) e configure **seu** provedor de modelo.

## 1. Ferramentas

| Ferramenta | Verificação | Esperado |
|---|---|---|
| Java 21 (JDK) | `java -version` | `21.x` (versões mais novas também compilam o projeto) |
| git | `git --version` | qualquer versão recente |
| OpenCode | `opencode --version` | `1.19.x` (mínimo 1.18 para os modelos gratuitos) |
| Conta no GitHub | — | para fazer o fork e abrir PR no roteiro 05 |

Maven **não** precisa estar instalado: o projeto usa o Maven Wrapper (`./mvnw`, ou `mvnw.cmd` no Windows).
A primeira execução baixa o Maven e as dependências (precisa de internet).

### Instalando em casa (opcional)

- Java 21: [Adoptium Temurin](https://adoptium.net) ou `sdk install java 21-tem` (SDKMAN).
- OpenCode: `npm install -g opencode-ai@1.19` ou `curl -fsSL https://opencode.ai/install | bash`.

> **Por que fixar a versão?** O OpenCode evolui rápido: o plano gratuito do OpenCode Zen exige a
> versão 1.18 ou mais nova, e a documentação atual já descreve um formato de configuração "V2"
> (com `permissions` em vez de `permission`). Os arquivos deste repositório foram testados com a 1.19.6.

## 2. Provedor de modelo gratuito

Um agente precisa de um modelo de linguagem. Escolha **uma opção principal e configure uma
segunda de reserva**: todos no laboratório saem pelo mesmo IP e os planos gratuitos têm limite de
requisições — se um provedor começar a recusar (`429`, "rate limit"), troque com `/models`.

### Opção A — OpenCode Zen (modelos gratuitos do próprio OpenCode) — recomendada

1. Na pasta do projeto, rode `opencode`.
2. Digite `/models` e escolha um modelo do provedor **OpenCode Zen** cujo nome termina em `-free`
   (não precisa de conta). Para ver a lista no terminal:
   `opencode models opencode --refresh | grep free`.
3. Se aparecer *"Model is unavailable"*, o catálogo local está desatualizado: rode o comando acima
   com `--refresh` e escolha outro modelo `-free`. A lista de modelos gratuitos muda com frequência.

### Opção B — OpenRouter (modelos `:free`)

1. Crie conta em [openrouter.ai](https://openrouter.ai) e gere uma API key.
2. `opencode auth login` → *OpenRouter* → cole a chave.
3. Em `/models`, escolha um modelo com sufixo `:free`.

### Opção C — GitHub Copilot

Se você tem Copilot Free ou o pacote GitHub Education: `opencode auth login` → *GitHub Copilot* →
siga o código de dispositivo no navegador.

### Opção D — Google Gemini

Gere uma API key gratuita no Google AI Studio e use `opencode auth login` → *Google*.

> ⚠️ **Privacidade.** Vários modelos gratuitos usam o que você envia para treinar ou melhorar o
> modelo. Isso é aceitável para este projeto de exemplo, mas **nunca** use modelos gratuitos com
> código, dados pessoais ou segredos da sua empresa sem verificar a política do provedor.

> ⚠️ **Chaves.** Sua API key fica em `~/.local/share/opencode/auth.json`. Em máquina compartilhada
> do laboratório, rode `opencode auth logout` ao final do minicurso.

## 3. Teste rápido

```bash
cd minicurso-agentes-weti2026
./mvnw test
opencode run -m opencode/<modelo>-free "Em uma frase: o que este projeto faz?"
```

Se o `./mvnw test` terminou com `BUILD SUCCESS` e o agente respondeu, você está pronto.
