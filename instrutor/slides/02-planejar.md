---
marp: true
paginate: true
header: 'wETI 2026 · Agentes de Codificação'
---

# Planejar antes de construir

---

## Especificação é o melhor prompt

- **Regras** numeradas e verificáveis
- **Exemplos** concretos (entradas e saídas)
- **Casos de borda** e o que está **fora do escopo**
- Critério de pronto: *quais testes provam que funciona?*

---

## Plan → critique → build

1. Agente **plan**: proponha arquivos, mudanças e testes. *Sem código.*
2. **Você** critica: falta regra? escopo extra? risco?
3. Agente **build**, uma etapa por vez, testes entre etapas
4. Revisar o diff, commit

---

## Sinais de que o agente se perdeu

- Mexe em arquivos que nada têm a ver com a tarefa
- Altera testes para "passar"
- Repete a mesma tentativa em loop
- Esquece decisões do começo da sessão

Reação: `Esc`, `/undo`, prompt mais específico, ou `/new` com um resumo

---

# Roteiro 03 → `roteiros/03-feature.md`
