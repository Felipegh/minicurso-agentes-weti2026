# Roteiro 05 — achados esperados no `pr-relatorio.patch`

Use para conduzir a discussão depois que a turma rodar `/revisar HEAD~1`.

| Severidade | Achado | Onde |
|---|---|---|
| Crítica | **Injeção de JPQL**: parâmetro `nome` concatenado na query. Ex.: `?nome=x' or '1'='1` retorna tudo | `porInstituicao`, 1ª query |
| Alta | **Dados pessoais**: expõe e-mail de todos os inscritos, sem autenticação (LGPD) | `linha.put("email", ...)` |
| Alta | **Erro engolido**: `catch (Exception e)` devolve lista vazia; falhas viram "nenhum inscrito" | bloco `catch` |
| Média | **Bug**: conta e lista inscrições `CANCELADA` e `LISTA_ESPERA` como inscritos | ambas as queries |
| Média | **N+1**: uma query de contagem por linha do resultado | laço `for` |
| Média | **Sem testes** para o endpoint novo | — |
| Baixa | Lógica e acesso a dados no controller, `Map` em vez de DTO; destoa do `AGENTS.md` | classe toda |

Pontos de discussão:
- O agente achou a injeção? Classificou certo a severidade?
- Ele sabia que mostrar e-mail é um problema? (Contexto de negócio e legal: o humano decide.)
- Houve "achados" inventados ou só de estilo?

Uma correção de referência está na branch `gabarito`, commit `gabarito(r5)`.
