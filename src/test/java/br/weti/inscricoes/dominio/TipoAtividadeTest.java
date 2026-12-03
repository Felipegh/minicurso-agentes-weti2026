package br.weti.inscricoes.dominio;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/** Teste unitário puro: sem contexto Spring e sem banco. */
class TipoAtividadeTest {

    @Test
    void palestraValeUmaHoraIndependenteDaDuracao() {
        assertThat(TipoAtividade.PALESTRA.cargaHoraria(Duration.ofHours(3))).isEqualTo(1);
    }

    @Test
    void palestraValeUmaHoraMesmoComDuracaoZero() {
        assertThat(TipoAtividade.PALESTRA.cargaHoraria(Duration.ZERO)).isEqualTo(1);
    }

    @Test
    void minicursoUsaADuracaoEmHoras() {
        assertThat(TipoAtividade.MINICURSO.cargaHoraria(Duration.ofHours(4))).isEqualTo(4);
    }

    @Test
    void minicursoConverteMinutosEmFracaoDeHora() {
        assertThat(TipoAtividade.MINICURSO.cargaHoraria(Duration.ofMinutes(90))).isEqualTo(1.5);
    }

    @Test
    void minicursoSemDuracaoTemCargaZero() {
        assertThat(TipoAtividade.MINICURSO.cargaHoraria(Duration.ZERO)).isZero();
    }

    @Test
    void oficinaAplicaFatorUmEMeio() {
        assertThat(TipoAtividade.OFICINA.cargaHoraria(Duration.ofHours(3))).isEqualTo(4.5);
    }

    @Test
    void oficinaConverteMinutosEmFracaoDeHora() {
        assertThat(TipoAtividade.OFICINA.cargaHoraria(Duration.ofMinutes(90))).isEqualTo(2.25);
    }

    @Test
    void oficinaSemDuracaoTemCargaZero() {
        assertThat(TipoAtividade.OFICINA.cargaHoraria(Duration.ZERO)).isZero();
    }
}
