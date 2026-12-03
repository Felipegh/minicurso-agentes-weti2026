package br.weti.inscricoes.servico;

import br.weti.inscricoes.dominio.Atividade;
import br.weti.inscricoes.dominio.Inscricao;
import br.weti.inscricoes.dominio.Participante;
import br.weti.inscricoes.dominio.StatusInscricao;
import br.weti.inscricoes.repositorio.InscricaoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ValidadorInscricao {

    static final int LIMITE_INSCRICOES_POR_PARTICIPANTE = 4;
    static final int LIMITE_LISTA_ESPERA = 10;

    private final InscricaoRepository inscricaoRepository;

    public ValidadorInscricao(InscricaoRepository inscricaoRepository) {
        this.inscricaoRepository = inscricaoRepository;
    }

    public void validar(Participante participante, Atividade novaAtividade) {
        List<Inscricao> ativas = inscricaoRepository.findByParticipanteIdAndStatusIn(
                participante.getId(), List.of(StatusInscricao.CONFIRMADA, StatusInscricao.LISTA_ESPERA));

        // não pode ter duas inscrições ativas (confirmada ou em espera) na mesma atividade
        for (Inscricao i : ativas) {
            if (i.getAtividade().getId().equals(novaAtividade.getId())) {
                throw new RegraNegocioException("Participante já inscrito nesta atividade");
            }
        }

        List<Inscricao> confirmadas = ativas.stream()
                .filter(i -> i.getStatus() == StatusInscricao.CONFIRMADA)
                .toList();

        // limite de inscrições confirmadas por participante
        if (confirmadas.size() >= LIMITE_INSCRICOES_POR_PARTICIPANTE) {
            throw new RegraNegocioException("Limite de inscrições atingido");
        }

        // conflito de horário (somente contra inscrições confirmadas)
        for (Inscricao i : confirmadas) {
            Atividade outra = i.getAtividade();
            if (outra.getInicio().isBefore(novaAtividade.getFim())
                    && outra.getFim().isAfter(novaAtividade.getInicio())) {
                throw new RegraNegocioException("Conflito de horário com a atividade " + outra.getTitulo());
            }
        }
    }

    public void validarLimiteListaEspera(long naEspera) {
        if (naEspera >= LIMITE_LISTA_ESPERA) {
            throw new RegraNegocioException("Lista de espera cheia (limite de " + LIMITE_LISTA_ESPERA + ")");
        }
    }
}
