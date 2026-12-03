package br.weti.inscricoes.web;

import br.weti.inscricoes.dominio.Inscricao;
import br.weti.inscricoes.servico.InscricaoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/api/atividades")
public class AtividadeController {

    private final InscricaoService inscricaoService;

    public AtividadeController(InscricaoService inscricaoService) {
        this.inscricaoService = inscricaoService;
    }

    @GetMapping("/{id}/lista-espera")
    public List<ItemListaEspera> listaEspera(@PathVariable Long id) {
        List<Inscricao> espera = inscricaoService.listarListaEspera(id);
        return IntStream.range(0, espera.size())
                .mapToObj(i -> {
                    Inscricao inscricao = espera.get(i);
                    return new ItemListaEspera(i + 1, inscricao.getParticipante().getId(),
                            inscricao.getParticipante().getNome(), inscricao.getDataHora());
                })
                .toList();
    }

    public record ItemListaEspera(int posicao, Long participanteId, String nome, LocalDateTime dataHora) {
    }
}
