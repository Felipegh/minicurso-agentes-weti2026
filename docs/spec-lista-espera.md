# Spec — Lista de espera de inscrições

**Status:** implementada (modelo, promoção e endpoint cobertos por testes)
**Projeto:** `inscricoes-weti` (API REST de inscrições do wETI)
**Objetivo:** permitir que participantes entrem em lista de espera quando uma atividade lota, com
promoção automática ao cancelar uma inscrição confirmada.

Este documento é a fonte de verdade para a implementação e para os testes. Ele inclui a regra
**R7 — limite de 10 pessoas na lista de espera**.

## 1. Definições

- **Atividade lotada:** quantidade de inscrições `CONFIRMADA` da atividade é maior ou igual a
  `Atividade.vagas`.
- **Lista de espera:** inscrições com status `LISTA_ESPERA` da atividade.
- **Posição na fila:** índice 1-based da inscrição na lista de espera, ordenada por
  `dataHora` crescente e, em caso de empate, por `id` crescente.
- **Inscrição ativa:** inscrição com status `CONFIRMADA` ou `LISTA_ESPERA`. Inscrições
  `CANCELADA` não são ativas.
- **Vaga restante:** `Atividade.vagas - quantidade de CONFIRMADA` (nunca negativo na resposta).

## 2. Regras

### R1 — Atividade lotada gera lista de espera
Ao se inscrever em uma atividade lotada, a inscrição é criada com status `LISTA_ESPERA` e a
resposta HTTP é **201**. A resposta inclui `posicaoNaFila` (1 = próximo a ser chamado).

### R2 — Cancelamento de confirmada promove a mais antiga
Ao cancelar uma inscrição `CONFIRMADA`, a inscrição `LISTA_ESPERA` **mais antiga** daquela
atividade passa automaticamente para `CONFIRMADA` e o participante promovido é notificado.
Se a lista de espera estiver vazia, ninguém é promovido.

### R3 — Cancelamento de espera não promove ninguém
Cancelar uma inscrição `LISTA_ESPERA` apenas a marca como `CANCELADA`. Nenhuma outra inscrição
muda de status.

### R4 — Espera não conta para limite nem para choque de horário
Inscrições em lista de espera **não contam** para o limite de 4 inscrições do participante nem
para conflito de horário. As validações de limite e conflito continuam sendo feitas no momento da
inscrição, considerando **somente** inscrições `CONFIRMADA`. Na promoção, essas regras **não** são
revalidadas.

### R5 — Sem duplicidade ativa
Um participante não pode ter duas inscrições ativas na mesma atividade (uma `CONFIRMADA` e outra
`LISTA_ESPERA`, ou duas `LISTA_ESPERA`). Inscrições `CANCELADA` não bloqueiam nova inscrição.

### R6 — Consulta da lista de espera
`GET /api/atividades/{id}/lista-espera` lista as inscrições `LISTA_ESPERA` da atividade em ordem de
chegada, com `posicao`, `participanteId`, `nome` e `dataHora`.

### R7 — Limite de 10 pessoas na lista de espera
A lista de espera de uma atividade tem **no máximo 10** inscrições `LISTA_ESPERA`.

- Com **9** pessoas na espera, a próxima inscrição entra como a **10ª** (posição 10) e recebe
  **201**.
- Com **10** pessoas na espera, qualquer nova tentativa de entrar na espera daquela atividade é
  recusada com **422** e **não cria inscrição**.
- A contagem considera apenas `LISTA_ESPERA`. `CONFIRMADA` e `CANCELADA` não ocupam posição na
  espera.
- O limite é por atividade, não por participante.
- Quando alguém sai da espera (cancelamento) ou é promovido, abre-se uma posição; a próxima
  tentativa válida volta a ser aceita.
- A recusa por limite **não** cria fila de requisições rejeitadas: quem recebeu 422 precisa tentar
  novamente depois.
- O limite só é avaliado quando a atividade está lotada. Se houver vaga, a inscrição é
  `CONFIRMADA` e o limite da espera não se aplica.

**Mensagem de erro sugerida:** `Lista de espera cheia (limite de 10)`.

## 3. Ordem de avaliação no `POST /api/inscricoes`

A ordem importa para definir qual erro prevalece:

1. Participante existe? Não → **404**.
2. Atividade existe? Não → **404**.
3. Participante já tem inscrição **ativa** na atividade? Sim → **422** (R5).
4. Participante já tem 4 inscrições **`CONFIRMADA`**? Sim → **422 "Limite de inscrições atingido"** (R4).
5. A nova atividade conflita com alguma `CONFIRMADA` do participante? Sim → **422 "Conflito de horário"** (R4).
6. Há vaga (`confirmadas < vagas`)? Sim → cria `CONFIRMADA` (201).
7. Não há vaga e a espera tem **menos de 10**: cria `LISTA_ESPERA` (201), com `posicaoNaFila`.
8. Não há vaga e a espera tem **10 ou mais**: **422** (R7).

Consequências intencionais:
- Quem já tem 4 confirmadas recebe erro de **limite**, mesmo que a espera esteja cheia (passos 4 antes de 8).
- Quem tem conflito de horário recebe erro de **conflito**, mesmo que a espera esteja cheia.
- O limite de 10 não é verificado para inscrições confirmadas.

## 4. Contrato HTTP

### `POST /api/inscricoes`

Requisição:

```json
{ "participanteId": 3, "atividadeId": 2 }
```

Resposta **201** (lista de espera):

```json
{
  "id": 42,
  "participante": "Carla Dias",
  "atividade": "Oficina de Git",
  "status": "LISTA_ESPERA",
  "cargaHoraria": 4.5,
  "vagasRestantes": 0,
  "posicaoNaFila": 10
}
```

Resposta **201** (confirmada): igual ao contrato atual, **sem** `posicaoNaFila`.

Resposta **422** (espera cheia):

```json
{
  "type": "about:blank",
  "title": "Unprocessable Entity",
  "status": 422,
  "detail": "Lista de espera cheia (limite de 10)",
  "instance": "/api/inscricoes"
}
```

`vagasRestantes` continua considerando **apenas** `CONFIRMADA`. Lista de espera não altera esse
número e ele nunca deve ser negativo.

### `GET /api/atividades/{id}/lista-espera`

Resposta **200**:

```json
[
  { "posicao": 1, "participanteId": 3, "nome": "Carla Dias",   "dataHora": "2026-12-03T15:00:00" },
  { "posicao": 2, "participanteId": 7, "nome": "Diego Alves",  "dataHora": "2026-12-03T15:01:00" }
]
```

- Lista vazia → `[]` com **200**.
- Atividade inexistente → **404** (decisão proposta; ver pendências).
- `posicao` é recalculada na leitura (1..n), nunca armazenada.

## 5. Critérios de aceite

```gherkin
Cenário: 10ª pessoa entra na lista de espera
  Dado que a atividade está lotada e tem 9 pessoas na lista de espera
  Quando um participante elegível se inscreve
  Então a resposta é 201 com status LISTA_ESPERA e posicaoNaFila 10
  E a lista de espera passa a ter 10 pessoas

Cenário: 11ª pessoa é recusada
  Dado que a atividade está lotada e tem 10 pessoas na lista de espera
  Quando outro participante elegível tenta se inscrever
  Então a resposta é 422 com detalhe "Lista de espera cheia (limite de 10)"
  E nenhuma inscrição é criada
  E a lista de espera continua com 10 pessoas

Cenário: cancelar uma espera libera posição
  Dado que a atividade está lotada e tem 10 pessoas na lista de espera
  Quando uma dessas inscrições é cancelada
  Então a lista passa a ter 9 pessoas
  E uma nova inscrição elegível é aceita como 10ª (201, posicaoNaFila 10)

Cenário: promoção libera posição
  Dado que a atividade está lotada, tem 10 pessoas na lista de espera
  E uma inscrição CONFIRMADA é cancelada
  Quando a promoção ocorre
  Então a lista passa a ter 9 pessoas
  E uma nova inscrição elegível é aceita como 10ª

Cenário: limite é por atividade
  Dado que a atividade A tem 10 pessoas na lista de espera
  Quando um participante se inscreve na atividade B, que também está lotada
  Então ele pode entrar na lista de espera de B, se B tiver menos de 10

Cenário: atividade com vaga não usa lista de espera
  Dado que a atividade tem vaga disponível
  Quando um participante se inscreve
  Então ele é CONFIRMADO (201), independentemente de a espera estar cheia

Cenário: limite de inscrições do participante tem precedência
  Dado que o participante já tem 4 inscrições CONFIRMADAS
  Quando ele tenta entrar na lista de espera de uma atividade lotada com 10 pessoas
  Então a resposta é 422 "Limite de inscrições atingido"
```

## 6. Matriz de testes mínimos

| # | Cenário | Tipo | Asserções principais |
|---|---|---|---|
| 1 | 10ª entrada na espera | serviço + MockMvc | 201, `LISTA_ESPERA`, `posicaoNaFila=10` |
| 2 | 11ª tentativa | serviço + MockMvc | 422, detalhe "Lista de espera cheia", sem novo registro |
| 3 | Cancelar uma espera e entrar outra | serviço | espera volta a 10; nova posição 10 |
| 4 | Promover e entrar outra | serviço | espera 9; novo aceito; promovido correto |
| 5 | `CANCELADA` não conta | serviço | 10 ativas + N canceladas ainda aceita/recusa corretamente |
| 6 | Limite por atividade | serviço | espera cheia em A não bloqueia B |
| 7 | Vaga disponível ignora limite | serviço | 201 `CONFIRMADA` |
| 8 | Limite do participante antes da espera cheia | serviço | 422 de limite, não de espera cheia |
| 9 | Lista continua ordenada após recusa | MockMvc | posições 1..10 inalteradas |
| 10 | Vagas restantes não muda | serviço + MockMvc | `0`, nunca negativo |

**Setup:** a Oficina de Git (atividade 2) tem 2 vagas. Para os testes, confirmar 2 participantes e
criar participantes adicionais via repositório até completar 10 na espera (IDs 3..12).

### Teste existente que muda de comportamento

O teste `InscricaoServiceTest.recusaTerceiraInscricaoEmAtividadeComDuasVagas` foi escrito para a
regra antiga: a 3ª inscrição na Oficina de Git (2 vagas) era **recusada** com 422. Com a lista de
espera, a 3ª inscrição passa a ser **aceita como `LISTA_ESPERA` (201)**.

Portanto, **alterar esse teste é correto**, porque a especificação mudou o comportamento. O que
**não** é aceitável:

- apagar o teste;
- afrouxar a asserção de que existem no máximo 2 `CONFIRMADA` (o overbooking continua proibido);
- remover a verificação de que a 3ª foi aceita, deixando o teste passar sem checar o status.

O teste deve ser reescrito para provar o novo contrato:

```java
@Test
void terceiraInscricaoEmAtividadeLotadaVaiParaListaDeEspera() {
    service.inscrever(1L, 2L);   // CONFIRMADA
    service.inscrever(2L, 2L);   // CONFIRMADA (2 vagas preenchidas)

    var resposta = service.inscrever(3L, 2L);

    assertThat(resposta.get("status")).isEqualTo("LISTA_ESPERA");
    assertThat(resposta.get("posicaoNaFila")).isEqualTo(1);
    assertThat(resposta.get("vagasRestantes")).isEqualTo(0);
    // e continua valendo: exatamente 2 CONFIRMADA na atividade 2
}
```

A garantia de "nunca mais de `vagas` confirmadas" deve continuar coberta — de preferência com uma
asserção explícita de contagem, e não apenas pela ausência da 3ª confirmação.

## 7. Onde implementar (orientação para quem for codar)

- `dominio/StatusInscricao.java`: adicionar `LISTA_ESPERA`.
- `dominio/Inscricao.java`: transições `colocarEmListaEspera()` e `confirmar()`.
- `repositorio/InscricaoRepository.java`: consultas ordenadas por `dataHora` + `id` e contagem de
  `LISTA_ESPERA` por atividade.
- `servico/InscricaoService.java`: aplicar a ordem da seção 3 e a constante
  `LIMITE_LISTA_ESPERA = 10`.
- `web/AtividadeController.java`: novo `GET /api/atividades/{id}/lista-espera`.
- Testes: `InscricaoServiceTest` e `AtividadeControllerTest`.
- O limite de 10 deve ser uma constante nomeada, não um número mágico dentro do `if`.

## 8. Fora de escopo

- Interface gráfica ou notificação por e-mail real (o projeto simula com `System.out`).
- Limite de listas de espera por participante.
- Revalidar limite/choque no momento da promoção.
- Fila persistente de tentativas recusadas.
- Controle de concorrência/lock para garantir o limite sob requisições simultâneas (registrar como
  limitação conhecida).

## 9. Pendências que precisam de decisão antes do código

1. `posicaoNaFila` em inscrição confirmada: omitir (proposta) ou retornar `null`/`0`?
2. `GET /api/atividades/{id}/lista-espera` para atividade inexistente: 404 (proposta) ou `200 []`?
3. Incluir `inscricaoId` na resposta da lista de espera além dos quatro campos da spec?
4. Notificação: manter `System.out` e testar com `CapturedOutput`, ou extrair um `Notificador`
   injetável?
5. Mensagem exata do 422: `"Lista de espera cheia (limite de 10)"` está aprovada?
