package br.weti.inscricoes.servico;

import br.weti.inscricoes.dominio.Atividade;
import br.weti.inscricoes.dominio.Inscricao;
import br.weti.inscricoes.dominio.Participante;
import br.weti.inscricoes.dominio.StatusInscricao;
import br.weti.inscricoes.repositorio.AtividadeRepository;
import br.weti.inscricoes.repositorio.InscricaoRepository;
import br.weti.inscricoes.repositorio.ParticipanteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class InscricaoService {

    private final InscricaoRepository inscricaoRepository;
    private final ParticipanteRepository participanteRepository;
    private final AtividadeRepository atividadeRepository;
    private final ValidadorInscricao validador;
    private final Notificador notificador;

    public InscricaoService(InscricaoRepository inscricaoRepository,
                            ParticipanteRepository participanteRepository,
                            AtividadeRepository atividadeRepository,
                            ValidadorInscricao validador,
                            Notificador notificador) {
        this.inscricaoRepository = inscricaoRepository;
        this.participanteRepository = participanteRepository;
        this.atividadeRepository = atividadeRepository;
        this.validador = validador;
        this.notificador = notificador;
    }

    @Transactional
    public InscricaoResposta inscrever(Long participanteId, Long atividadeId) {
        Participante p = participanteRepository.findById(participanteId).orElse(null);
        if (p == null) {
            throw new RecursoNaoEncontradoException("Participante " + participanteId + " não encontrado");
        }
        Atividade a = atividadeRepository.findById(atividadeId).orElse(null);
        if (a == null) {
            throw new RecursoNaoEncontradoException("Atividade " + atividadeId + " não encontrada");
        }

        validador.validar(p, a);

        long confirmados = inscricaoRepository.countByAtividadeIdAndStatus(a.getId(), StatusInscricao.CONFIRMADA);
        long naEspera = inscricaoRepository.countByAtividadeIdAndStatus(a.getId(), StatusInscricao.LISTA_ESPERA);

        Inscricao inscricao;
        Integer posicaoNaFila = null;
        int vagasRestantes;

        if (confirmados < a.getVagas()) {
            inscricao = inscricaoRepository.save(new Inscricao(p, a, LocalDateTime.now()));
            vagasRestantes = (int) Math.max(0, a.getVagas() - confirmados - 1);
        } else {
            validador.validarLimiteListaEspera(naEspera);
            inscricao = new Inscricao(p, a, LocalDateTime.now());
            inscricao.colocarEmListaEspera();
            inscricao = inscricaoRepository.save(inscricao);
            posicaoNaFila = (int) naEspera + 1;
            vagasRestantes = (int) Math.max(0, a.getVagas() - confirmados);
        }

        if (inscricao.getStatus() == StatusInscricao.CONFIRMADA) {
            notificador.confirmacao(inscricao);
        } else {
            notificador.listaEspera(inscricao, posicaoNaFila);
        }

        return montarResposta(inscricao, posicaoNaFila, vagasRestantes);
    }

    @Transactional
    public void cancelar(Long inscricaoId) {
        Inscricao inscricao = inscricaoRepository.findById(inscricaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Inscrição " + inscricaoId + " não encontrada"));
        if (inscricao.getStatus() == StatusInscricao.CANCELADA) {
            throw new RegraNegocioException("Inscrição já cancelada");
        }

        boolean eraConfirmada = inscricao.getStatus() == StatusInscricao.CONFIRMADA;
        inscricao.cancelar();
        notificador.cancelamento(inscricao);

        if (eraConfirmada) {
            // promove a inscrição em espera mais antiga, sem revalidar limite nem choque de horário
            inscricaoRepository.findFirstByAtividadeIdAndStatusOrderByDataHoraAscIdAsc(
                            inscricao.getAtividade().getId(), StatusInscricao.LISTA_ESPERA)
                    .ifPresent(proxima -> {
                        proxima.confirmar();
                        notificador.confirmacao(proxima);
                    });
        }
    }

    public List<Inscricao> listarDoParticipante(Long participanteId) {
        return inscricaoRepository.findByParticipanteId(participanteId);
    }

    public List<Inscricao> listarListaEspera(Long atividadeId) {
        if (!atividadeRepository.existsById(atividadeId)) {
            throw new RecursoNaoEncontradoException("Atividade " + atividadeId + " não encontrada");
        }
        return inscricaoRepository.findByAtividadeIdAndStatusOrderByDataHoraAscIdAsc(
                atividadeId, StatusInscricao.LISTA_ESPERA);
    }

    public List<Participante> listarParticipantesDoEvento(Long eventoId, StatusInscricao status) {
        Map<Long, Participante> porId = new LinkedHashMap<>();
        for (Inscricao inscricao : inscricaoRepository
                .findByAtividadeEventoIdAndStatusOrderByParticipanteNomeAsc(eventoId, status)) {
            porId.putIfAbsent(inscricao.getParticipante().getId(), inscricao.getParticipante());
        }
        return List.copyOf(porId.values());
    }

    public int vagasRestantes(Atividade a) {
        long confirmados = inscricaoRepository.countByAtividadeIdAndStatus(a.getId(), StatusInscricao.CONFIRMADA);
        return (int) Math.max(0, a.getVagas() - confirmados);
    }

    private double calcularCargaHoraria(Atividade a) {
        return a.getTipo().cargaHoraria(Duration.between(a.getInicio(), a.getFim()));
    }

    private InscricaoResposta montarResposta(Inscricao inscricao, Integer posicaoNaFila, int vagasRestantes) {
        Participante p = inscricao.getParticipante();
        Atividade a = inscricao.getAtividade();

        return new InscricaoResposta(
                inscricao.getId(),
                p.getNome(),
                a.getTitulo(),
                inscricao.getStatus().name(),
                calcularCargaHoraria(a),
                vagasRestantes,
                posicaoNaFila);
    }

}
