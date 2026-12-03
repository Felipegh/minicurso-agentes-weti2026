package br.weti.inscricoes.servico;

import br.weti.inscricoes.dominio.Atividade;
import br.weti.inscricoes.dominio.Evento;
import br.weti.inscricoes.dominio.Inscricao;
import br.weti.inscricoes.dominio.Participante;
import br.weti.inscricoes.dominio.StatusInscricao;
import br.weti.inscricoes.dominio.TipoAtividade;
import br.weti.inscricoes.repositorio.InscricaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Teste unitário puro: sem contexto Spring e sem banco.
 * O repositório é um mock e as entidades são instanciadas em memória.
 */
class ValidadorInscricaoTest {

    private final InscricaoRepository repositorio = mock(InscricaoRepository.class);
    private final ValidadorInscricao validador = new ValidadorInscricao(repositorio);

    private final Participante ana = comId(new Participante("Ana", "ana@exemplo.com", "UFX"), 1L);
    private final Evento evento = new Evento("wETI", "Natal",
            LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 10));

    @BeforeEach
    void semInscricoesAtivas() {
        when(repositorio.findByParticipanteIdAndStatusIn(any(), any())).thenReturn(List.of());
    }

    @Test
    void aceitaParticipanteSemInscricoesAtivas() {
        Atividade nova = atividade(10L, "Nova", TipoAtividade.MINICURSO, "2026-12-08T13:00", "2026-12-08T17:00");

        assertThatCode(() -> validador.validar(ana, nova)).doesNotThrowAnyException();
    }

    @Test
    void consultaApenasInscricoesConfirmadasEEmEspera() {
        validador.validar(ana, atividade(10L, "Nova", TipoAtividade.MINICURSO,
                "2026-12-08T13:00", "2026-12-08T17:00"));

        verify(repositorio).findByParticipanteIdAndStatusIn(
                1L, List.of(StatusInscricao.CONFIRMADA, StatusInscricao.LISTA_ESPERA));
    }

    @Test
    void recusaDuplicidadeComInscricaoConfirmada() {
        Atividade git = atividade(2L, "Oficina de Git", TipoAtividade.OFICINA,
                "2026-12-08T09:00", "2026-12-08T12:00");
        dadoQueParticipanteTem(inscricao(git, StatusInscricao.CONFIRMADA));

        assertThatThrownBy(() -> validador.validar(ana, git))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Participante já inscrito nesta atividade");
    }

    @Test
    void recusaDuplicidadeComInscricaoEmListaDeEspera() {
        Atividade git = atividade(2L, "Oficina de Git", TipoAtividade.OFICINA,
                "2026-12-08T09:00", "2026-12-08T12:00");
        dadoQueParticipanteTem(inscricao(git, StatusInscricao.LISTA_ESPERA));

        assertThatThrownBy(() -> validador.validar(ana, git))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Participante já inscrito nesta atividade");
    }

    @Test
    void aceitaQuandoParticipanteTemTresConfirmadas() {
        dadoQueParticipanteTem(
                inscricao(atividade(1L, "A", TipoAtividade.PALESTRA, "2026-12-07T19:00", "2026-12-07T20:00"), StatusInscricao.CONFIRMADA),
                inscricao(atividade(2L, "B", TipoAtividade.OFICINA, "2026-12-08T09:00", "2026-12-08T12:00"), StatusInscricao.CONFIRMADA),
                inscricao(atividade(3L, "C", TipoAtividade.MINICURSO, "2026-12-08T13:00", "2026-12-08T17:00"), StatusInscricao.CONFIRMADA));

        Atividade nova = atividade(4L, "Nova", TipoAtividade.PALESTRA, "2026-12-10T09:00", "2026-12-10T10:00");

        assertThatCode(() -> validador.validar(ana, nova)).doesNotThrowAnyException();
    }

    @Test
    void recusaQuandoJaTemQuatroConfirmadas() {
        dadoQueParticipanteTem(
                inscricao(atividade(1L, "A", TipoAtividade.PALESTRA, "2026-12-07T19:00", "2026-12-07T20:00"), StatusInscricao.CONFIRMADA),
                inscricao(atividade(2L, "B", TipoAtividade.OFICINA, "2026-12-08T09:00", "2026-12-08T12:00"), StatusInscricao.CONFIRMADA),
                inscricao(atividade(3L, "C", TipoAtividade.MINICURSO, "2026-12-08T13:00", "2026-12-08T17:00"), StatusInscricao.CONFIRMADA),
                inscricao(atividade(5L, "D", TipoAtividade.MINICURSO, "2026-12-09T08:00", "2026-12-09T12:00"), StatusInscricao.CONFIRMADA));

        Atividade nova = atividade(4L, "Nova", TipoAtividade.PALESTRA, "2026-12-10T09:00", "2026-12-10T10:00");

        assertThatThrownBy(() -> validador.validar(ana, nova))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Limite de inscrições atingido");
    }

    @Test
    void listaDeEsperaNaoContaParaOLimiteDeQuatro() {
        dadoQueParticipanteTem(
                inscricao(atividade(1L, "A", TipoAtividade.PALESTRA, "2026-12-07T19:00", "2026-12-07T20:00"), StatusInscricao.CONFIRMADA),
                inscricao(atividade(2L, "B", TipoAtividade.OFICINA, "2026-12-08T09:00", "2026-12-08T12:00"), StatusInscricao.CONFIRMADA),
                inscricao(atividade(3L, "C", TipoAtividade.MINICURSO, "2026-12-08T13:00", "2026-12-08T17:00"), StatusInscricao.CONFIRMADA),
                inscricao(atividade(5L, "D", TipoAtividade.MINICURSO, "2026-12-09T08:00", "2026-12-09T12:00"), StatusInscricao.LISTA_ESPERA));

        Atividade nova = atividade(4L, "Nova", TipoAtividade.PALESTRA, "2026-12-10T09:00", "2026-12-10T10:00");

        assertThatCode(() -> validador.validar(ana, nova)).doesNotThrowAnyException();
    }

    @Test
    void recusaChoqueDeHorarioComAtividadeConfirmada() {
        Atividade git = atividade(2L, "Oficina de Git", TipoAtividade.OFICINA,
                "2026-12-08T09:00", "2026-12-08T12:00");
        dadoQueParticipanteTem(inscricao(git, StatusInscricao.CONFIRMADA));

        Atividade sobreposta = atividade(4L, "Segurança em APIs", TipoAtividade.PALESTRA,
                "2026-12-08T11:00", "2026-12-08T12:00");

        assertThatThrownBy(() -> validador.validar(ana, sobreposta))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Conflito de horário com a atividade Oficina de Git");
    }

    @Test
    void aceitaHorariosAdjacentesSemSobreposicao() {
        Atividade git = atividade(2L, "Oficina de Git", TipoAtividade.OFICINA,
                "2026-12-08T09:00", "2026-12-08T12:00");
        dadoQueParticipanteTem(inscricao(git, StatusInscricao.CONFIRMADA));

        Atividade seguinte = atividade(3L, "Agentes", TipoAtividade.MINICURSO,
                "2026-12-08T12:00", "2026-12-08T17:00");

        assertThatCode(() -> validador.validar(ana, seguinte)).doesNotThrowAnyException();
    }

    @Test
    void listaDeEsperaNaoBloqueiaPorChoqueDeHorario() {
        Atividade git = atividade(2L, "Oficina de Git", TipoAtividade.OFICINA,
                "2026-12-08T09:00", "2026-12-08T12:00");
        dadoQueParticipanteTem(inscricao(git, StatusInscricao.LISTA_ESPERA));

        Atividade sobreposta = atividade(4L, "Segurança em APIs", TipoAtividade.PALESTRA,
                "2026-12-08T11:00", "2026-12-08T12:00");

        assertThatCode(() -> validador.validar(ana, sobreposta)).doesNotThrowAnyException();
    }

    @Test
    void aceitaNonaPessoaNaListaDeEspera() {
        assertThatCode(() -> validador.validarLimiteListaEspera(9)).doesNotThrowAnyException();
    }

    @Test
    void recusaQuandoJaExistemDezNaListaDeEspera() {
        assertThatThrownBy(() -> validador.validarLimiteListaEspera(10))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Lista de espera cheia (limite de 10)");
    }

    private void dadoQueParticipanteTem(Inscricao... ativas) {
        when(repositorio.findByParticipanteIdAndStatusIn(any(), any())).thenReturn(Arrays.asList(ativas));
    }

    private Inscricao inscricao(Atividade atividade, StatusInscricao status) {
        Inscricao inscricao = new Inscricao(ana, atividade, LocalDateTime.now());
        if (status == StatusInscricao.LISTA_ESPERA) {
            inscricao.colocarEmListaEspera();
        }
        return inscricao;
    }

    private Atividade atividade(long id, String titulo, TipoAtividade tipo, String inicio, String fim) {
        Atividade atividade = new Atividade(evento, titulo, tipo,
                LocalDateTime.parse(inicio), LocalDateTime.parse(fim), 10);
        return comId(atividade, id);
    }

    /** O id é gerado pelo banco; no teste unitário ele é injetado em memória. */
    private static <T> T comId(T entidade, Long id) {
        try {
            Field campo = entidade.getClass().getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(entidade, id);
            return entidade;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Não foi possível definir o id de "
                    + entidade.getClass().getSimpleName(), e);
        }
    }
}
