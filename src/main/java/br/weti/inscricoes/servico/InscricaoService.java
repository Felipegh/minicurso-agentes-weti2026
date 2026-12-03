package br.weti.inscricoes.servico;

import br.weti.inscricoes.dominio.Atividade;
import br.weti.inscricoes.dominio.Inscricao;
import br.weti.inscricoes.dominio.Participante;
import br.weti.inscricoes.dominio.StatusInscricao;
import br.weti.inscricoes.dominio.TipoAtividade;
import br.weti.inscricoes.repositorio.AtividadeRepository;
import br.weti.inscricoes.repositorio.InscricaoRepository;
import br.weti.inscricoes.repositorio.ParticipanteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class InscricaoService {

    static final int LIMITE_INSCRICOES_POR_PARTICIPANTE = 4;
    static final int LIMITE_LISTA_ESPERA = 10;

    private final InscricaoRepository inscricaoRepository;
    private final ParticipanteRepository participanteRepository;
    private final AtividadeRepository atividadeRepository;

    public InscricaoService(InscricaoRepository inscricaoRepository,
                            ParticipanteRepository participanteRepository,
                            AtividadeRepository atividadeRepository) {
        this.inscricaoRepository = inscricaoRepository;
        this.participanteRepository = participanteRepository;
        this.atividadeRepository = atividadeRepository;
    }

    @Transactional
    public Map<String, Object> inscrever(Long participanteId, Long atividadeId) {
        Participante p = participanteRepository.findById(participanteId).orElse(null);
        if (p == null) {
            throw new RecursoNaoEncontradoException("Participante " + participanteId + " não encontrado");
        }
        Atividade a = atividadeRepository.findById(atividadeId).orElse(null);
        if (a == null) {
            throw new RecursoNaoEncontradoException("Atividade " + atividadeId + " não encontrada");
        }

        List<Inscricao> ativas = inscricaoRepository.findByParticipanteIdAndStatusIn(
                p.getId(), List.of(StatusInscricao.CONFIRMADA, StatusInscricao.LISTA_ESPERA));

        // não pode ter duas inscrições ativas (confirmada ou em espera) na mesma atividade
        for (Inscricao i : ativas) {
            if (i.getAtividade().getId().equals(a.getId())) {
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
            if (outra.getInicio().isBefore(a.getFim()) && outra.getFim().isAfter(a.getInicio())) {
                throw new RegraNegocioException("Conflito de horário com a atividade " + outra.getTitulo());
            }
        }

        long confirmados = inscricaoRepository.countByAtividadeIdAndStatus(a.getId(), StatusInscricao.CONFIRMADA);
        long naEspera = inscricaoRepository.countByAtividadeIdAndStatus(a.getId(), StatusInscricao.LISTA_ESPERA);

        Inscricao inscricao;
        Integer posicaoNaFila = null;
        int vagasRestantes;

        if (confirmados < a.getVagas()) {
            inscricao = inscricaoRepository.save(new Inscricao(p, a, LocalDateTime.now()));
            vagasRestantes = (int) Math.max(0, a.getVagas() - confirmados - 1);
        } else {
            if (naEspera >= LIMITE_LISTA_ESPERA) {
                throw new RegraNegocioException("Lista de espera cheia (limite de " + LIMITE_LISTA_ESPERA + ")");
            }
            inscricao = new Inscricao(p, a, LocalDateTime.now());
            inscricao.colocarEmListaEspera();
            inscricao = inscricaoRepository.save(inscricao);
            posicaoNaFila = (int) naEspera + 1;
            vagasRestantes = (int) Math.max(0, a.getVagas() - confirmados);
        }

        if (inscricao.getStatus() == StatusInscricao.CONFIRMADA) {
            notificarConfirmacao(inscricao);
        } else {
            notificarListaEspera(inscricao, posicaoNaFila);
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
        notificarCancelamento(inscricao);

        if (eraConfirmada) {
            // promove a inscrição em espera mais antiga, sem revalidar limite nem choque de horário
            inscricaoRepository.findFirstByAtividadeIdAndStatusOrderByDataHoraAscIdAsc(
                            inscricao.getAtividade().getId(), StatusInscricao.LISTA_ESPERA)
                    .ifPresent(proxima -> {
                        proxima.confirmar();
                        notificarConfirmacao(proxima);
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

    public int vagasRestantes(Atividade a) {
        long confirmados = inscricaoRepository.countByAtividadeIdAndStatus(a.getId(), StatusInscricao.CONFIRMADA);
        return (int) Math.max(0, a.getVagas() - confirmados);
    }

    private double calcularCargaHoraria(Atividade a) {
        if (a.getTipo() == TipoAtividade.MINICURSO) {
            return Duration.between(a.getInicio(), a.getFim()).toMinutes() / 60.0;
        }
        if (a.getTipo() == TipoAtividade.PALESTRA) {
            return 1;
        }
        if (a.getTipo() == TipoAtividade.OFICINA) {
            return Duration.between(a.getInicio(), a.getFim()).toMinutes() / 60.0 * 1.5;
        }
        return 0;
    }

    private Map<String, Object> montarResposta(Inscricao inscricao, Integer posicaoNaFila, int vagasRestantes) {
        Participante p = inscricao.getParticipante();
        Atividade a = inscricao.getAtividade();

        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("id", inscricao.getId());
        resposta.put("participante", p.getNome());
        resposta.put("atividade", a.getTitulo());
        resposta.put("status", inscricao.getStatus().name());
        resposta.put("cargaHoraria", calcularCargaHoraria(a));
        resposta.put("vagasRestantes", vagasRestantes);
        if (posicaoNaFila != null) {
            resposta.put("posicaoNaFila", posicaoNaFila);
        }
        return resposta;
    }

    private void notificarConfirmacao(Inscricao inscricao) {
        Participante p = inscricao.getParticipante();
        Atividade a = inscricao.getAtividade();
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
        String corpo = "Olá, " + p.getNome() + "!\n"
                + "Sua inscrição em \"" + a.getTitulo() + "\" foi confirmada.\n"
                + "Início: " + a.getInicio().format(f) + "\n"
                + "Carga horária: " + calcularCargaHoraria(a) + "h\n"
                + "Equipe wETI";
        System.out.println("[EMAIL para " + p.getEmail() + "]\n" + corpo);
    }

    private void notificarListaEspera(Inscricao inscricao, int posicaoNaFila) {
        Participante p = inscricao.getParticipante();
        Atividade a = inscricao.getAtividade();
        System.out.println("[EMAIL para " + p.getEmail() + "]\n"
                + "Olá, " + p.getNome() + "!\n"
                + "A atividade \"" + a.getTitulo() + "\" está lotada. "
                + "Você está na lista de espera na posição " + posicaoNaFila + ".\n"
                + "Equipe wETI");
    }

    private void notificarCancelamento(Inscricao inscricao) {
        System.out.println("[EMAIL para " + inscricao.getParticipante().getEmail() + "]\n"
                + "Sua inscrição em \"" + inscricao.getAtividade().getTitulo() + "\" foi cancelada.");
    }
}
