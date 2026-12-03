package br.weti.inscricoes.dominio;

import java.time.Duration;

public enum TipoAtividade {
    MINICURSO {
        @Override
        public double cargaHoraria(Duration duracao) {
            return horas(duracao);
        }
    },
    PALESTRA {
        @Override
        public double cargaHoraria(Duration duracao) {
            return 1;
        }
    },
    OFICINA {
        @Override
        public double cargaHoraria(Duration duracao) {
            return horas(duracao) * 1.5;
        }
    };

    public abstract double cargaHoraria(Duration duracao);

    private static double horas(Duration duracao) {
        return duracao.toMinutes() / 60.0;
    }
}
