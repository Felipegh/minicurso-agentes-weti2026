package br.weti.inscricoes.servico;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class ParticipanteServiceTest {

    @Autowired
    ParticipanteService service;

    @Test
    void recusaEmailDuplicadoIgnorandoCaixa() {
        assertThatThrownBy(() -> service.cadastrar("Ana Clone", "Ana@Exemplo.com", "UFX"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Já existe");
    }
}
