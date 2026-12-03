package br.weti.inscricoes.dominio;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class TipoAtividadeTest {

    @Test
    void palestraValeUmaHoraIndependenteDaDuracao() {
        assertThat(TipoAtividade.PALESTRA.cargaHoraria(Duration.ofHours(3))).isEqualTo(1);
    }

    @Test
    void minicursoUsaADuracaoEmHoras() {
        assertThat(TipoAtividade.MINICURSO.cargaHoraria(Duration.ofHours(4))).isEqualTo(4);
    }

    @Test
    void oficinaAplicaFatorUmEMeio() {
        assertThat(TipoAtividade.OFICINA.cargaHoraria(Duration.ofHours(3))).isEqualTo(4.5);
    }
}
