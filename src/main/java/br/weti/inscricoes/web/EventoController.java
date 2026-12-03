package br.weti.inscricoes.web;

import br.weti.inscricoes.dominio.Atividade;
import br.weti.inscricoes.dominio.Evento;
import br.weti.inscricoes.dominio.StatusInscricao;
import br.weti.inscricoes.dominio.TipoAtividade;
import br.weti.inscricoes.repositorio.AtividadeRepository;
import br.weti.inscricoes.repositorio.EventoRepository;
import br.weti.inscricoes.servico.InscricaoService;
import br.weti.inscricoes.servico.RecursoNaoEncontradoException;
import br.weti.inscricoes.servico.RegraNegocioException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/eventos")
public class EventoController {

    private final EventoRepository eventoRepository;
    private final AtividadeRepository atividadeRepository;
    private final InscricaoService inscricaoService;

    public EventoController(EventoRepository eventoRepository,
                            AtividadeRepository atividadeRepository,
                            InscricaoService inscricaoService) {
        this.eventoRepository = eventoRepository;
        this.atividadeRepository = atividadeRepository;
        this.inscricaoService = inscricaoService;
    }

    @GetMapping
    public List<Evento> listar() {
        return eventoRepository.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Evento criar(@Valid @RequestBody NovoEvento req) {
        if (req.dataFim().isBefore(req.dataInicio())) {
            throw new RegraNegocioException("A data de fim não pode ser anterior à data de início");
        }
        return eventoRepository.save(
                new Evento(req.nome().trim(), req.local(), req.dataInicio(), req.dataFim()));
    }

    @GetMapping("/{id}/atividades")
    public List<AtividadeResposta> atividades(@PathVariable Long id) {
        return atividadeRepository.findByEventoIdOrderByInicio(id).stream()
                .map(a -> new AtividadeResposta(a.getId(), a.getTitulo(), a.getTipo().name(),
                        a.getInicio(), a.getFim(), a.getVagas(), inscricaoService.vagasRestantes(a)))
                .toList();
    }

    @GetMapping("/{id}/participantes")
    public List<ParticipanteResposta> participantes(
            @PathVariable Long id,
            @RequestParam(defaultValue = "CONFIRMADA") StatusInscricao status) {
        eventoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento " + id + " não encontrado"));
        return inscricaoService.listarParticipantesDoEvento(id, status).stream()
                .map(p -> new ParticipanteResposta(p.getId(), p.getNome(), p.getEmail(), p.getInstituicao()))
                .toList();
    }

    @PostMapping("/{id}/atividades")
    @ResponseStatus(HttpStatus.CREATED)
    public AtividadeResposta criarAtividade(@PathVariable Long id, @Valid @RequestBody NovaAtividade req) {
        Evento evento = eventoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento " + id + " não encontrado"));
        if (!req.fim().isAfter(req.inicio())) {
            throw new RegraNegocioException("O fim da atividade deve ser depois do início");
        }
        Atividade atividade = atividadeRepository.save(
                new Atividade(evento, req.titulo().trim(), req.tipo(), req.inicio(), req.fim(), req.vagas()));
        return new AtividadeResposta(atividade.getId(), atividade.getTitulo(), atividade.getTipo().name(),
                atividade.getInicio(), atividade.getFim(), atividade.getVagas(), atividade.getVagas());
    }

    public record NovoEvento(@NotBlank String nome, String local,
                             @NotNull LocalDate dataInicio, @NotNull LocalDate dataFim) {
    }

    public record NovaAtividade(@NotBlank String titulo, @NotNull TipoAtividade tipo,
                                @NotNull LocalDateTime inicio, @NotNull LocalDateTime fim,
                                @Min(1) int vagas) {
    }

    public record AtividadeResposta(Long id, String titulo, String tipo, LocalDateTime inicio,
                                    LocalDateTime fim, int vagas, int vagasRestantes) {
    }

    public record ParticipanteResposta(Long id, String nome, String email, String instituicao) {
    }
}
