package br.weti.inscricoes.servico;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record InscricaoResposta(
        Long id,
        String participante,
        String atividade,
        String status,
        double cargaHoraria,
        int vagasRestantes,
        Integer posicaoNaFila) {
}
