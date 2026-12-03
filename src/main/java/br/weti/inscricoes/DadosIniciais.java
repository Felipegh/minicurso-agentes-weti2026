package br.weti.inscricoes;

import br.weti.inscricoes.dominio.Atividade;
import br.weti.inscricoes.dominio.Evento;
import br.weti.inscricoes.dominio.Participante;
import br.weti.inscricoes.repositorio.AtividadeRepository;
import br.weti.inscricoes.repositorio.EventoRepository;
import br.weti.inscricoes.repositorio.ParticipanteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static br.weti.inscricoes.dominio.TipoAtividade.MINICURSO;
import static br.weti.inscricoes.dominio.TipoAtividade.OFICINA;
import static br.weti.inscricoes.dominio.TipoAtividade.PALESTRA;

/**
 * Popula o banco H2 em memória com dados de exemplo a cada inicialização.
 */
@Component
public class DadosIniciais implements CommandLineRunner {

    private final EventoRepository eventos;
    private final AtividadeRepository atividades;
    private final ParticipanteRepository participantes;

    public DadosIniciais(EventoRepository eventos, AtividadeRepository atividades,
                         ParticipanteRepository participantes) {
        this.eventos = eventos;
        this.atividades = atividades;
        this.participantes = participantes;
    }

    @Override
    public void run(String... args) {
        Evento weti = eventos.save(new Evento("wETI 2026", "Campus Central",
                LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 9)));

        atividades.save(new Atividade(weti, "Abertura", PALESTRA,
                dia(7, 19, 0), dia(7, 20, 0), 200));
        atividades.save(new Atividade(weti, "Oficina de Git", OFICINA,
                dia(8, 9, 0), dia(8, 12, 0), 2));
        atividades.save(new Atividade(weti, "Agentes de Codificação", MINICURSO,
                dia(8, 13, 0), dia(8, 17, 0), 30));
        atividades.save(new Atividade(weti, "Segurança em APIs REST", PALESTRA,
                dia(8, 14, 0), dia(8, 15, 0), 100));
        atividades.save(new Atividade(weti, "Kotlin para quem já sabe Java", MINICURSO,
                dia(9, 8, 0), dia(9, 12, 0), 25));

        Evento teste = eventos.save(new Evento("Evento Teste", "Sala 101",
                LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 11)));

        atividades.save(new Atividade(teste, "Atividade Teste", PALESTRA,
                dia(10, 9, 0), dia(10, 10, 0), 5));

        participantes.save(new Participante("Ana Souza", "ana@exemplo.com", "UFX"));
        participantes.save(new Participante("Bruno Lima", "bruno@exemplo.com", "IFY"));
        participantes.save(new Participante("Carla Dias", "carla@exemplo.com", "UFX"));
    }

    private static LocalDateTime dia(int dia, int hora, int minuto) {
        return LocalDateTime.of(2026, 12, dia, hora, minuto);
    }
}
