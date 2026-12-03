package br.weti.inscricoes.web;

import br.weti.inscricoes.dominio.Participante;
import br.weti.inscricoes.repositorio.ParticipanteRepository;
import br.weti.inscricoes.servico.InscricaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AtividadeControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    InscricaoService inscricaoService;

    @Autowired
    ParticipanteRepository participantes;

    @Test
    void listaEsperaRetornaOrdemEPosicoes() throws Exception {
        inscricaoService.inscrever(1L, 2L);
        inscricaoService.inscrever(2L, 2L);
        inscricaoService.inscrever(3L, 2L);
        inscricaoService.inscrever(criarParticipante("Diego Alves").getId(), 2L);

        mvc.perform(get("/api/atividades/2/lista-espera"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].posicao").value(1))
                .andExpect(jsonPath("$[0].participanteId").value(3))
                .andExpect(jsonPath("$[0].nome").value("Carla Dias"))
                .andExpect(jsonPath("$[0].dataHora").exists())
                .andExpect(jsonPath("$[1].posicao").value(2))
                .andExpect(jsonPath("$[1].nome").value("Diego Alves"));
    }

    @Test
    void listaEsperaVaziaRetornaArrayVazio() throws Exception {
        mvc.perform(get("/api/atividades/2/lista-espera"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void listaEsperaDeAtividadeInexistenteRetorna404() throws Exception {
        mvc.perform(get("/api/atividades/999/lista-espera"))
                .andExpect(status().isNotFound());
    }

    @Test
    void inscricaoEmAtividadeLotadaRetorna201ComPosicaoNaFila() throws Exception {
        inscricaoService.inscrever(1L, 2L);
        inscricaoService.inscrever(2L, 2L);

        mvc.perform(post("/api/inscricoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"participanteId\": 3, \"atividadeId\": 2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("LISTA_ESPERA"))
                .andExpect(jsonPath("$.posicaoNaFila").value(1))
                .andExpect(jsonPath("$.vagasRestantes").value(0));
    }

    @Test
    void respostaConfirmadaNaoIncluiPosicaoNaFila() throws Exception {
        mvc.perform(post("/api/inscricoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"participanteId\": 1, \"atividadeId\": 3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMADA"))
                .andExpect(jsonPath("$.posicaoNaFila").doesNotExist());
    }

    @Test
    void decimaPrimeiraEntradaNaListaDeEsperaRetorna422() throws Exception {
        inscricaoService.inscrever(1L, 2L);
        inscricaoService.inscrever(2L, 2L);
        inscricaoService.inscrever(3L, 2L);
        for (int i = 0; i < 9; i++) {
            inscricaoService.inscrever(criarParticipante("Espera " + i).getId(), 2L);
        }
        Participante excedente = criarParticipante("Excedente");

        mvc.perform(post("/api/inscricoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"participanteId\": " + excedente.getId() + ", \"atividadeId\": 2}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Lista de espera cheia (limite de 10)"));
    }

    private Participante criarParticipante(String nome) {
        String email = nome.toLowerCase().replaceAll("[^a-z0-9]", ".") + "@teste.com";
        return participantes.save(new Participante(nome, email, "Teste"));
    }
}
