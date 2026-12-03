# Arquitetura — `inscricoes-weti`

Documento de referência da API de inscrições do wETI 2026. Descreve as camadas, o modelo de
domínio e o contrato HTTP atual.

- **Stack:** Java 21, Spring Boot 3.5, Spring Data JPA, Hibernate, H2 em memória, Bean Validation.
- **Build:** Maven Wrapper (`./mvnw` ou `.\mvnw.cmd` no Windows).
- **Porta padrão:** `8080`.
- **Banco:** `jdbc:h2:mem:weti` (usuário `SA`, sem senha), schema recriado a cada inicialização
  (`spring.jpa.hibernate.ddl-auto=create-drop`). Console em `/h2-console`.

## Camadas

```mermaid
flowchart LR
    C[Cliente HTTP] --> W["web<br/>Controllers + DTOs + ErroHandler"]
    W --> S["servico<br/>regras de negócio + @Transactional"]
    S --> R["repositorio<br/>Spring Data JPA"]
    R --> DB[("H2 em memória")]
    W -. erros .-> H["ErroHandler<br/>ProblemDetail 404/422"]
    S --> D["dominio<br/>entidades e enums"]
```

| Camada | Pacote | Responsabilidade | Principais classes |
|---|---|---|---|
| Web | `br.weti.inscricoes.web` | Expõe REST, valida entrada (`@Valid`), define status HTTP, traduz exceções em `ProblemDetail`. Sem regra de negócio. | `EventoController`, `AtividadeController`, `ParticipanteController`, `InscricaoController`, `ErroHandler` |
| Serviço | `br.weti.inscricoes.servico` | Orquestração, regras de negócio, validação, notificação e limites transacionais. | `InscricaoService`, `ValidadorInscricao`, `Notificador`, `NotificadorConsole`, `InscricaoResposta`, `ParticipanteService`, `RegraNegocioException`, `RecursoNaoEncontradoException` |
| Repositório | `br.weti.inscricoes.repositorio` | Persistência via interfaces do Spring Data JPA; consultas derivadas do nome do método. | `EventoRepository`, `AtividadeRepository`, `ParticipanteRepository`, `InscricaoRepository` |
| Domínio | `br.weti.inscricoes.dominio` | Entidades JPA e enums. Estado alterado por métodos (`cancelar()`), sem lógica de aplicação. | `Evento`, `Atividade`, `Participante`, `Inscricao`, `TipoAtividade`, `StatusInscricao` |
| Infraestrutura | `br.weti.inscricoes` | Bootstrap e carga inicial. | `InscricoesApplication`, `DadosIniciais` |

**Fluxo de uma requisição:** Controller recebe e valida o DTO → chama o serviço → o serviço delega
as regras de elegibilidade ao `ValidadorInscricao` e chama os repositórios → Hibernate executa o
SQL no H2 → a notificação é delegada ao `NotificadorConsole` → a resposta é montada como
`InscricaoResposta` e serializada em JSON. `RegraNegocioException` vira **422** e
`RecursoNaoEncontradoException` vira **404**, ambas como `application/problem+json` (`ErroHandler`).

## Entidades e relacionamentos

```mermaid
classDiagram
    class Evento {
        +Long id
        +String nome
        +String local
        +LocalDate dataInicio
        +LocalDate dataFim
    }

    class Atividade {
        +Long id
        +String titulo
        +TipoAtividade tipo
        +LocalDateTime inicio
        +LocalDateTime fim
        +int vagas
    }

    class Participante {
        +Long id
        +String nome
        +String email
        +String instituicao
    }

    class Inscricao {
        +Long id
        +LocalDateTime dataHora
        +StatusInscricao status
        +colocarEmListaEspera()
        +confirmar()
        +cancelar()
    }

    class TipoAtividade {
        <<enumeration>>
        MINICURSO
        PALESTRA
        OFICINA
    }

    class StatusInscricao {
        <<enumeration>>
        CONFIRMADA
        LISTA_ESPERA
        CANCELADA
    }

    Evento "1" --> "0..*" Atividade : possui
    Participante "1" --> "0..*" Inscricao : faz
    Atividade "1" --> "0..*" Inscricao : recebe
    Atividade --> TipoAtividade : classifica
    Inscricao --> StatusInscricao : estado
```

### Detalhes do mapeamento

| Entidade | Tabela | Campos / restrições |
|---|---|---|
| `Evento` | `evento` | `id` (PK gerada), `nome`, `local`, `dataInicio`, `dataFim` |
| `Atividade` | `atividade` | `id` (PK), `titulo`, `tipo` (enum `STRING`), `inicio`, `fim`, `vagas`, `evento_id` (FK `NOT NULL`) |
| `Participante` | `participante` | `id` (PK), `nome`, `email` (**unique**), `instituicao` |
| `Inscricao` | `inscricao` | `id` (PK), `participante_id` (FK `NOT NULL`), `atividade_id` (FK `NOT NULL`), `dataHora`, `status` (enum `STRING`) |

- As associações são **unidirecionais** (`@ManyToOne` em `Atividade` e `Inscricao`); não há
  coleções `@OneToMany` nas entidades pai.
- `Atividade.evento` tem `@JsonIgnore`: o evento não aparece no JSON de atividade.
- `Inscricao` é uma entidade de associação com atributos próprios (`dataHora`, `status`), não uma
  simples tabela de junção.
- Não há `cascade` nem `orphanRemoval`; não existem endpoints para excluir evento, atividade ou
  participante.
- `Inscricao` nasce com status `CONFIRMADA`. Se a atividade está lotada, o serviço chama
  `colocarEmListaEspera()` antes de salvar. A promoção chama `confirmar()` e o cancelamento chama
  `cancelar()`; `CANCELADA` é terminal.

## Endpoints

Base: `http://localhost:8080`. Datas/horas em ISO-8601; enums em maiúsculas.

| Método | Caminho | Entrada | Resposta de sucesso | Status | Descrição |
|---|---|---|---|---|---|
| `GET` | `/api/eventos` | — | `Evento[]` | `200` | Lista todos os eventos. |
| `POST` | `/api/eventos` | `{ nome, local, dataInicio, dataFim }` | `Evento` | `201` | Cria evento. `nome`, `dataInicio` e `dataFim` obrigatórios; `dataFim` não pode ser anterior a `dataInicio` (**422**). |
| `GET` | `/api/eventos/{id}/atividades` | — | `AtividadeResposta[]` | `200` | Atividades do evento, ordenadas por início, com `vagasRestantes`. Evento inexistente retorna lista vazia. |
| `GET` | `/api/eventos/{id}/participantes` | `?status=CONFIRMADA` (opcional) | `ParticipanteResposta[]` | `200` | Participantes distintos com inscrição no status informado em qualquer atividade do evento, ordenados por nome. Padrão `CONFIRMADA`; aceita `LISTA_ESPERA` e `CANCELADA`. Evento inexistente **404**. |
| `POST` | `/api/eventos/{id}/atividades` | `{ titulo, tipo, inicio, fim, vagas }` | `AtividadeResposta` | `201` | Cria atividade no evento. `tipo` ∈ `MINICURSO`, `PALESTRA`, `OFICINA`; `vagas >= 1`; `fim` deve ser depois de `inicio` (**422**); evento inexistente **404**. |
| `POST` | `/api/participantes` | `{ nome, email, instituicao }` | `Participante` | `201` | Cadastra participante. `nome` e `email` obrigatórios; e-mail normalizado e único (**422** se duplicado). |
| `GET` | `/api/participantes/{id}` | — | `Participante` | `200` | Busca participante; inexistente **404**. |
| `GET` | `/api/participantes/{id}/inscricoes` | — | `Inscricao[]` | `200` | Inscrições do participante (confirmadas, em espera e canceladas); participante inexistente **404**. |
| `POST` | `/api/inscricoes` | `{ participanteId, atividadeId }` | `{ id, participante, atividade, status, cargaHoraria, vagasRestantes }` + `posicaoNaFila` se em espera | `201` | Cria inscrição `CONFIRMADA` ou, se lotada, `LISTA_ESPERA` com `posicaoNaFila`. Participante/atividade inexistentes **404**; regras de negócio violadas **422**. |
| `DELETE` | `/api/inscricoes/{id}` | — | — | `204` | Cancela inscrição. Se era `CONFIRMADA`, promove a `LISTA_ESPERA` mais antiga da atividade. Inexistente **404**; já cancelada **422**. |
| `GET` | `/api/atividades/{id}/lista-espera` | — | `ItemListaEspera[]` | `200` | Lista a espera em ordem de chegada, com `posicao`, `participanteId`, `nome` e `dataHora`. Atividade inexistente **404**. |

### Exemplo de resposta — `AtividadeResposta`

```json
{
  "id": 3,
  "titulo": "Agentes de Codificação",
  "tipo": "MINICURSO",
  "inicio": "2026-12-08T13:00:00",
  "fim": "2026-12-08T17:00:00",
  "vagas": 30,
  "vagasRestantes": 29
}
```

### Exemplo de resposta — lista de espera

`POST /api/inscricoes` em atividade lotada:

```json
{
  "id": 3,
  "participante": "Carla Dias",
  "atividade": "Oficina de Git",
  "status": "LISTA_ESPERA",
  "cargaHoraria": 4.5,
  "vagasRestantes": 0,
  "posicaoNaFila": 1
}
```

### Exemplo de resposta — `GET /api/atividades/{id}/lista-espera`

```json
[
  { "posicao": 1, "participanteId": 3, "nome": "Carla Dias", "dataHora": "2026-12-03T15:00:00" }
]
```

### Regras aplicadas em `POST /api/inscricoes`

Ordem de avaliação (define qual erro prevalece):

1. Participante precisa existir → senão **404**.
2. Atividade precisa existir → senão **404**.
3. Sem inscrição **ativa** (`CONFIRMADA` ou `LISTA_ESPERA`) do participante na mesma atividade →
   senão **422**.
4. Máximo de **4** inscrições `CONFIRMADA` por participante → senão **422**.
5. Sem sobreposição de horário com atividades **confirmadas** (intervalos adjacentes não
   conflitam) → senão **422**.
6. Se `confirmados < vagas`: cria `CONFIRMADA` (**201**).
7. Se lotada e a espera tem menos de **10**: cria `LISTA_ESPERA` (**201**) com `posicaoNaFila`.
8. Se lotada e a espera tem **10**: **422** `"Lista de espera cheia (limite de 10)"`.

Outras regras:

- `vagasRestantes = max(0, vagas - confirmados)`; lista de espera **não** consome vaga.
- Inscrições `LISTA_ESPERA` **não** contam para o limite de 4 nem para conflito de horário.
- Cancelar uma `CONFIRMADA` promove a `LISTA_ESPERA` mais antiga (ordem por `dataHora`, desempate
  por `id`), sem revalidar limite ou choque.
- Cancelar uma `LISTA_ESPERA` apenas a cancela; ninguém é promovido.
- Inscrições `CANCELADA` não contam para duplicidade, limite, conflito, vagas nem espera.
- Carga horária: palestra = 1h; oficina = duração × 1,5; minicurso = duração.

## Erros

Formato `ProblemDetail` (`application/problem+json`):

```json
{
  "type": "about:blank",
  "title": "Unprocessable Entity",
  "status": 422,
  "detail": "Atividade lotada",
  "instance": "/api/inscricoes"
}
```

| Situação | Status |
|---|---|
| Corpo inválido / campo obrigatório ausente | `400` |
| Recurso não encontrado | `404` |
| Regra de negócio violada | `422` |

## Limitações conhecidas

- Sem autenticação/autorização: todos os endpoints são abertos.
- H2 em memória: dados criados via API são perdidos ao reiniciar; o seed é recriado.
- Validações de vagas, duplicidade e limite da espera não são atômicas; requisições concorrentes
  podem furar limites (não há lock nem constraint única por atividade/participante).
- `GET /api/eventos/{id}/atividades` não valida a existência do evento (retorna `200 []`), enquanto
  `GET /api/atividades/{id}/lista-espera` retorna **404**.
- O “e-mail” de confirmação, espera, promoção e cancelamento é apenas `System.out.println`.
- A promoção não revalida limite de 4 nem choque de horário (decisão de escopo da spec).

## Referências

- `README.md` — visão geral e roteiros do minicurso.
- `AGENTS.md` — comandos e convenções para agentes de codificação.
- `docs/spec-lista-espera.md` — especificação da lista de espera (R1–R7).
- `docs/notas-legado.md` — regras herdadas do sistema anterior.
- `src/main/java/br/weti/inscricoes/DadosIniciais.java` — dados de exemplo e IDs do seed.
