package br.weti.inscricoes.servico;

import br.weti.inscricoes.dominio.Inscricao;

public interface Notificador {

    void confirmacao(Inscricao inscricao);

    void listaEspera(Inscricao inscricao, int posicaoNaFila);

    void cancelamento(Inscricao inscricao);
}
