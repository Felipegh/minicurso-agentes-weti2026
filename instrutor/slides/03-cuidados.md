---
marp: true
paginate: true
header: 'wETI 2026 · Agentes de Codificação'
---

# Cuidados no uso de agentes

---

## Riscos

| Risco | Exemplo | Defesa |
|---|---|---|
| Prompt injection | instrução escondida em arquivo, issue, página | permissões `ask`/`deny`; ler o que o agente propõe |
| Segredos | senha no `.properties` enviada ao provedor | variáveis de ambiente; `deny` para `.env` |
| Alucinação | API/anotação que não existe | compilar, testar, conferir a doc |
| Código "quase certo" | teste enfraquecido, escopo extra | revisar todo diff |
| Dados | modelo gratuito que treina com seu código | política do provedor |

---

## Você continua sendo o autor

- O commit é seu; a responsabilidade também
- Revisão humana + testes + CI
- Permissões mínimas: o agente precisa mesmo de `git push`?

---

# Roteiro 06 → `roteiros/06-cuidados.md`
