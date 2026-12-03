package br.weti.inscricoes.servico;

import br.weti.inscricoes.dominio.Atividade;
import br.weti.inscricoes.dominio.TipoAtividade;
import br.weti.inscricoes.repositorio.AtividadeRepository;
import br.weti.inscricoes.repositorio.EventoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class InscricaoServiceTest {

    @Autowired
    InscricaoService service;

    @Autowired
    AtividadeRepository atividades;

    @Autowired
    EventoRepository eventos;

    @Test
    void recusaTerceiraInscricaoEmAtividadeComDuasVagas() {
        service.inscrever(1L, 2L);
        service.inscrever(2L, 2L);

        assertThatThrownBy(() -> service.inscrever(3L, 2L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("lotada");
    }

    @Test
    void recusaSobreposicaoParcialDeHorario() {
        // atividade 3: 13h-17h; nova atividade: 16h-18h
        Atividade nova = criarAtividade("Nova 16h-18h", 16, 0, 18, 0);
        service.inscrever(2L, 3L);

        assertThatThrownBy(() -> service.inscrever(2L, nova.getId()))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Conflito");
    }

    @Test
    void recusaAtividadeContidaNaOutra() {
        // atividade 3: 13h-17h; atividade 4: 14h-15h
        service.inscrever(2L, 3L);

        assertThatThrownBy(() -> service.inscrever(2L, 4L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Conflito");
    }

    @Test
    void aceitaAtividadeAdjacente() {
        // atividade 2 termina às 12h; nova começa às 12h
        Atividade adjacente = criarAtividade("Adjacente 12h-13h", 12, 0, 13, 0);
        service.inscrever(1L, 2L);

        assertThatCode(() -> service.inscrever(1L, adjacente.getId()))
                .doesNotThrowAnyException();
    }

    @Test
    void recusaInscricaoDuplicadaNaMesmaAtividade() {
        service.inscrever(1L, 3L);

        assertThatThrownBy(() -> service.inscrever(1L, 3L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("já inscrito");
    }

    @Test
    void recusaQuintaInscricaoDoMesmoParticipante() {
        // atividades 1, 2, 3 e 5 não se sobrepõem no horário
        service.inscrever(1L, 1L);
        service.inscrever(1L, 2L);
        service.inscrever(1L, 3L);
        service.inscrever(1L, 5L);

        assertThatThrownBy(() -> service.inscrever(1L, 4L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Limite");
    }

    @Test
    void rejeitaParticipanteInexistente() {
        assertThatThrownBy(() -> service.inscrever(999L, 3L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("Participante 999");
    }

    @Test
    void rejeitaAtividadeInexistente() {
        assertThatThrownBy(() -> service.inscrever(1L, 999L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("Atividade 999");
    }

    @Test
    void recusaCancelamentoDeInscricaoJaCancelada() {
        var resposta = service.inscrever(1L, 3L);
        Long inscricaoId = (Long) resposta.get("id");
        service.cancelar(inscricaoId);

        assertThatThrownBy(() -> service.cancelar(inscricaoId))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("já cancelada");
    }

    private Atividade criarAtividade(String titulo, int horaInicio, int minutoInicio,
                                     int horaFim, int minutoFim) {
        var evento = eventos.findById(1L).orElseThrow();
        return atividades.save(new Atividade(evento, titulo, TipoAtividade.OFICINA,
                LocalDateTime.of(2026, 12, 8, horaInicio, minutoInicio),
                LocalDateTime.of(2026, 12, 8, horaFim, minutoFim), 10));
    }
}
