package br.weti.inscricoes.servico;

import br.weti.inscricoes.dominio.Atividade;
import br.weti.inscricoes.dominio.Participante;
import br.weti.inscricoes.dominio.StatusInscricao;
import br.weti.inscricoes.dominio.TipoAtividade;
import br.weti.inscricoes.repositorio.AtividadeRepository;
import br.weti.inscricoes.repositorio.EventoRepository;
import br.weti.inscricoes.repositorio.InscricaoRepository;
import br.weti.inscricoes.repositorio.ParticipanteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
@ExtendWith(OutputCaptureExtension.class)
class InscricaoServiceTest {

    @Autowired
    InscricaoService service;

    @Autowired
    AtividadeRepository atividades;

    @Autowired
    EventoRepository eventos;

    @Autowired
    InscricaoRepository inscricoes;

    @Autowired
    ParticipanteRepository participantes;

    @Test
    void terceiraInscricaoEmAtividadeLotadaVaiParaListaDeEspera() {
        service.inscrever(1L, 2L);
        service.inscrever(2L, 2L);

        var resposta = service.inscrever(3L, 2L);

        assertThat(resposta.get("status")).isEqualTo("LISTA_ESPERA");
        assertThat(resposta.get("posicaoNaFila")).isEqualTo(1);
        assertThat(resposta.get("vagasRestantes")).isEqualTo(0);
        assertThat(inscricoes.countByAtividadeIdAndStatus(2L, StatusInscricao.CONFIRMADA)).isEqualTo(2);
    }

    @Test
    void decimaEntradaNaListaDeEsperaEAceitaComPosicao10() {
        service.inscrever(1L, 2L);
        service.inscrever(2L, 2L);

        var decima = entrarNaListaDeEspera(3L, 2L);
        for (int i = 0; i < 9; i++) {
            decima = entrarNaListaDeEspera(criarParticipante("Espera " + i).getId(), 2L);
        }

        assertThat(decima.get("status")).isEqualTo("LISTA_ESPERA");
        assertThat(decima.get("posicaoNaFila")).isEqualTo(10);
        assertThat(inscricoes.countByAtividadeIdAndStatus(2L, StatusInscricao.LISTA_ESPERA)).isEqualTo(10);
    }

    @Test
    void decimaPrimeiraEntradaNaListaDeEsperaERecusada() {
        service.inscrever(1L, 2L);
        service.inscrever(2L, 2L);
        entrarNaListaDeEspera(3L, 2L);
        for (int i = 0; i < 9; i++) {
            entrarNaListaDeEspera(criarParticipante("Espera " + i).getId(), 2L);
        }
        Participante excedente = criarParticipante("Excedente");

        assertThatThrownBy(() -> service.inscrever(excedente.getId(), 2L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Lista de espera cheia")
                .hasMessageContaining("10");
        assertThat(inscricoes.countByAtividadeIdAndStatus(2L, StatusInscricao.LISTA_ESPERA)).isEqualTo(10);
    }

    @Test
    void listaDeEsperaNaoContaParaLimiteDeInscricoes() {
        // três confirmadas sem sobreposição: 1, 2 e 5
        service.inscrever(1L, 1L);
        service.inscrever(1L, 2L);
        service.inscrever(1L, 5L);

        Atividade lotada = criarAtividade(10, "Lotada 10/12", 10, 0, 11, 0, 1);
        service.inscrever(2L, lotada.getId());
        var espera = service.inscrever(1L, lotada.getId());
        assertThat(espera.get("status")).isEqualTo("LISTA_ESPERA");

        // a quarta confirmada continua permitida: a espera não conta para o limite
        var quarta = service.inscrever(1L, 3L);

        assertThat(quarta.get("status")).isEqualTo("CONFIRMADA");
    }

    @Test
    void listaDeEsperaNaoContaParaChoqueDeHorario() {
        service.inscrever(1L, 2L);
        service.inscrever(2L, 2L);
        var espera = service.inscrever(3L, 2L);
        assertThat(espera.get("status")).isEqualTo("LISTA_ESPERA");

        // atividade 10h-11h sobrepõe a espera 9h-12h, mas a espera não conta como choque
        Atividade sobreposta = criarAtividade("Sobreposta 10h-11h", 10, 0, 11, 0, 10);
        var confirmada = service.inscrever(3L, sobreposta.getId());

        assertThat(confirmada.get("status")).isEqualTo("CONFIRMADA");
    }

    @Test
    void recusaInscricaoDuplicadaEmListaDeEspera() {
        service.inscrever(1L, 2L);
        service.inscrever(2L, 2L);
        service.inscrever(3L, 2L);

        assertThatThrownBy(() -> service.inscrever(3L, 2L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("já inscrito");
    }

    @Test
    void posicoesDaListaDeEsperaSeguemOrdemDeChegada() {
        service.inscrever(1L, 2L);
        service.inscrever(2L, 2L);

        var primeira = service.inscrever(3L, 2L);
        var segunda = service.inscrever(criarParticipante("Segundo").getId(), 2L);

        assertThat(primeira.get("posicaoNaFila")).isEqualTo(1);
        assertThat(segunda.get("posicaoNaFila")).isEqualTo(2);
    }

    @Test
    void vagasRestantesNaoFicaNegativaComListaDeEspera() {
        service.inscrever(1L, 2L);
        service.inscrever(2L, 2L);
        service.inscrever(3L, 2L);

        Atividade oficina = atividades.findById(2L).orElseThrow();

        assertThat(service.vagasRestantes(oficina)).isZero();
    }

    @Test
    void cancelarConfirmadaPromoveListaDeEsperaMaisAntiga(CapturedOutput output) {
        var confirmada1 = service.inscrever(1L, 2L);
        service.inscrever(2L, 2L);
        var espera1 = service.inscrever(3L, 2L);
        var espera2 = service.inscrever(criarParticipante("Segundo da fila").getId(), 2L);

        service.cancelar((Long) confirmada1.get("id"));

        assertThat(statusDa((Long) espera1.get("id"))).isEqualTo(StatusInscricao.CONFIRMADA);
        assertThat(statusDa((Long) espera2.get("id"))).isEqualTo(StatusInscricao.LISTA_ESPERA);
        assertThat(inscricoes.countByAtividadeIdAndStatus(2L, StatusInscricao.CONFIRMADA)).isEqualTo(2);
        assertThat(service.listarListaEspera(2L))
                .extracting(i -> i.getParticipante().getNome())
                .containsExactly("Segundo da fila");
        assertThat(output.getOut())
                .contains("Olá, Carla Dias!\nSua inscrição em \"Oficina de Git\" foi confirmada.");
    }

    @Test
    void cancelarListaDeEsperaNaoPromoveNinguem() {
        service.inscrever(1L, 2L);
        service.inscrever(2L, 2L);
        var espera = service.inscrever(3L, 2L);

        service.cancelar((Long) espera.get("id"));

        assertThat(statusDa((Long) espera.get("id"))).isEqualTo(StatusInscricao.CANCELADA);
        assertThat(inscricoes.countByAtividadeIdAndStatus(2L, StatusInscricao.CONFIRMADA)).isEqualTo(2);
        assertThat(service.listarListaEspera(2L)).isEmpty();
    }

    @Test
    void promocaoNaoRevalidaChoqueDeHorario() {
        var confirmada1 = service.inscrever(1L, 2L);
        service.inscrever(2L, 2L);
        var espera = service.inscrever(3L, 2L);

        // Carla já está na espera da Oficina (9h-12h) e confirma uma atividade sobreposta (10h-11h).
        Atividade sobreposta = criarAtividade("Sobreposta 10h-11h", 10, 0, 11, 0, 10);
        var confirmadaParalela = service.inscrever(3L, sobreposta.getId());
        assertThat(confirmadaParalela.get("status")).isEqualTo("CONFIRMADA");

        service.cancelar((Long) confirmada1.get("id"));

        assertThat(statusDa((Long) espera.get("id"))).isEqualTo(StatusInscricao.CONFIRMADA);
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

    private Map<String, Object> entrarNaListaDeEspera(Long participanteId, Long atividadeId) {
        return service.inscrever(participanteId, atividadeId);
    }

    private StatusInscricao statusDa(Long inscricaoId) {
        return inscricoes.findById(inscricaoId).orElseThrow().getStatus();
    }

    private Participante criarParticipante(String nome) {
        String email = nome.toLowerCase().replaceAll("[^a-z0-9]", ".") + "@teste.com";
        return participantes.save(new Participante(nome, email, "Teste"));
    }

    private Atividade criarAtividade(String titulo, int horaInicio, int minutoInicio,
                                     int horaFim, int minutoFim) {
        return criarAtividade(titulo, horaInicio, minutoInicio, horaFim, minutoFim, 10);
    }

    private Atividade criarAtividade(String titulo, int horaInicio, int minutoInicio,
                                     int horaFim, int minutoFim, int vagas) {
        return criarAtividade(8, titulo, horaInicio, minutoInicio, horaFim, minutoFim, vagas);
    }

    private Atividade criarAtividade(int dia, String titulo, int horaInicio, int minutoInicio,
                                     int horaFim, int minutoFim, int vagas) {
        var evento = eventos.findById(1L).orElseThrow();
        return atividades.save(new Atividade(evento, titulo, TipoAtividade.OFICINA,
                LocalDateTime.of(2026, 12, dia, horaInicio, minutoInicio),
                LocalDateTime.of(2026, 12, dia, horaFim, minutoFim), vagas));
    }
}
