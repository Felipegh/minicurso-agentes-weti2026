package br.weti.inscricoes.web;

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
class InscricaoControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void listaAtividadesDoEvento() throws Exception {
        mvc.perform(get("/api/eventos/1/atividades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void inscreveParticipanteEmAtividadeComVagas() throws Exception {
        mvc.perform(post("/api/inscricoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"participanteId\": 1, \"atividadeId\": 3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMADA"))
                .andExpect(jsonPath("$.atividade").value("Agentes de Codificação"));
    }
}
