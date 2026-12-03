package br.weti.inscricoes.web;

import br.weti.inscricoes.dominio.Inscricao;
import br.weti.inscricoes.dominio.Participante;
import br.weti.inscricoes.servico.InscricaoService;
import br.weti.inscricoes.servico.ParticipanteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/participantes")
public class ParticipanteController {

    private final ParticipanteService participanteService;
    private final InscricaoService inscricaoService;

    public ParticipanteController(ParticipanteService participanteService, InscricaoService inscricaoService) {
        this.participanteService = participanteService;
        this.inscricaoService = inscricaoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Participante cadastrar(@Valid @RequestBody NovoParticipante req) {
        return participanteService.cadastrar(req.nome(), req.email(), req.instituicao());
    }

    @GetMapping("/{id}")
    public Participante buscar(@PathVariable Long id) {
        return participanteService.buscar(id);
    }

    @GetMapping("/{id}/inscricoes")
    public List<Inscricao> inscricoes(@PathVariable Long id) {
        participanteService.buscar(id);
        return inscricaoService.listarDoParticipante(id);
    }

    public record NovoParticipante(@NotBlank String nome, @NotBlank @Email String email, String instituicao) {
    }
}
