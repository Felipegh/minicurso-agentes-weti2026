package br.weti.inscricoes.web;

import br.weti.inscricoes.servico.InscricaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EventoControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    InscricaoService inscricoes;

    @Test
    void listaParticipantesConfirmadosDoEventoEmOrdemAlfabetica() throws Exception {
        inscricoes.inscrever(2L, 3L); // Bruno
        inscricoes.inscrever(1L, 3L); // Ana
        inscricoes.inscrever(3L, 1L); // Carla

        mvc.perform(get("/api/eventos/1/participantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Ana Souza"))
                .andExpect(jsonPath("$[0].email").value("ana@exemplo.com"))
                .andExpect(jsonPath("$[0].instituicao").value("UFX"))
                .andExpect(jsonPath("$[1].nome").value("Bruno Lima"))
                .andExpect(jsonPath("$[2].nome").value("Carla Dias"));
    }

    @Test
    void naoRepeteParticipanteComDuasInscricoesNoEvento() throws Exception {
        inscricoes.inscrever(1L, 1L);
        inscricoes.inscrever(1L, 3L);

        mvc.perform(get("/api/eventos/1/participantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("Ana Souza"));
    }

    @Test
    void porPadraoNaoIncluiQuemEstaNaListaDeEspera() throws Exception {
        inscricoes.inscrever(1L, 2L);
        inscricoes.inscrever(2L, 2L);
        inscricoes.inscrever(3L, 2L); // lotada: Carla vai para a espera

        mvc.perform(get("/api/eventos/1/participantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nome").value("Ana Souza"))
                .andExpect(jsonPath("$[1].nome").value("Bruno Lima"));
    }

    @Test
    void filtraParticipantesDaListaDeEspera() throws Exception {
        inscricoes.inscrever(1L, 2L);
        inscricoes.inscrever(2L, 2L);
        inscricoes.inscrever(3L, 2L);

        mvc.perform(get("/api/eventos/1/participantes").param("status", "LISTA_ESPERA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("Carla Dias"));
    }

    @Test
    void eventoDoSeedSemInscricoesRetornaListaVazia() throws Exception {
        mvc.perform(get("/api/eventos/2/participantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void eventoInexistenteRetorna404() throws Exception {
        mvc.perform(get("/api/eventos/999/participantes"))
                .andExpect(status().isNotFound());
    }
}
