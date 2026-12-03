# Roteiro 00 — Setup e primeiro contato

**Tempo:** 15 min · **Branch de partida:** `main`

## Objetivo
Ter o projeto rodando, o OpenCode conectado a um modelo gratuito e entender a interface básica.

## Passos
1. Faça o fork, clone **o seu fork** e rode os testes (ver [SETUP.md](../SETUP.md)):
   ```bash
   ./mvnw test
   ```
2. Abra o agente na raiz do projeto:
   ```bash
   opencode
   ```
3. Escolha o modelo com `/models` (um `-free` do OpenCode Zen, ou outro provedor do SETUP).
4. Conheça os comandos que vamos usar:

   | Comando / tecla | Para quê |
   |---|---|
   | `Tab` | alterna entre os agentes **build** (edita e executa) e **plan** (só analisa e planeja) |
   | `/models` | troca o modelo |
   | `/undo` | desfaz a última alteração do agente |
   | `/new` | nova sessão (contexto limpo) |
   | `@arquivo` | anexa um arquivo ao prompt |
   | `!comando` | roda um comando de shell você mesmo |
   | `Esc` | interrompe o agente |

5. Primeiro prompt, no agente **plan**:
   > Que tipo de projeto é este? Quais tecnologias usa e como eu rodo os testes?
6. Observe **o que o agente fez** para responder: quais arquivos leu, quais comandos tentou rodar.
   Agentes funcionam em um ciclo *pensar → usar ferramenta → observar resultado → repetir*.

> ⚠️ **Cuidado:** este repositório tem um `opencode.json` que faz o agente **pedir permissão**
> antes de editar arquivos ou executar comandos (exceto testes e comandos git de leitura).
> Leia cada pedido antes de aprovar. Abra o arquivo e veja as regras.

## ✅ Como verificar
- `./mvnw test` terminou com `BUILD SUCCESS`.
- O agente respondeu mencionando Java 21, Spring Boot e `./mvnw test`.

## 🚀 Desafio extra
Peça ao agente para subir a aplicação e listar as atividades do evento com `curl`. Repare que ele
vai pedir permissão para `./mvnw spring-boot:run` — por quê? (dica: processo que não termina).
