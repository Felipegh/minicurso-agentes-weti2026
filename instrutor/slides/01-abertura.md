---
marp: true
paginate: true
header: 'wETI 2026 · Agentes de Codificação'
---

# Agentes de Codificação
### wETI 2026 · minicurso prático (4h)

---

## Combinados

- 25% conversa, 75% mão na massa
- Roteiros em `roteiros/`, um por bloco
- Ficou para trás? `git switch roteiro-0N`
- Dúvida? Levante a mão, ou pergunte ao vizinho (e ao agente!)

---

## Autocompletar → chat → agente

| | Quem decide o próximo passo? | Age no ambiente? |
|---|---|---|
| Autocompletar | você | não |
| Chat | você | não (você copia e cola) |
| **Agente** | **o modelo**, num ciclo | **sim**: lê, edita, executa |

---

## O ciclo de um agente

```
 objetivo ─► pensar ─► usar ferramenta ─► observar resultado ─┐
                ▲                                              │
                └──────────────── repetir ◄────────────────────┘
```

Ferramentas: ler arquivo, buscar, editar, rodar shell, buscar na web, chamar subagentes...

---

## OpenCode

- Agente de código aberto, de terminal, com vários provedores de modelo
- **build**: edita e executa · **plan**: só analisa e planeja (`Tab` alterna)
- Permissões configuráveis por projeto: `opencode.json`
- Instruções do projeto: `AGENTS.md`
- Comandos (`.opencode/commands/`) e agentes (`.opencode/agents/`) customizados

---

## Contexto é tudo

- O modelo só sabe o que está na janela de contexto
- O agente **busca** contexto lendo arquivos — isso custa tempo e tokens
- `AGENTS.md` dá o contexto essencial de graça em toda sessão
- Sessões longas degradam: `/compact`, `/new`

---

## O projeto: `inscricoes-weti`

API Spring Boot de inscrições no próprio wETI

⚠️ Tem bugs, dívida técnica e falta de testes **de propósito**

Vamos: entender → documentar → corrigir → evoluir → refatorar → revisar → automatizar

---

# Roteiro 00 → `roteiros/00-setup.md`
