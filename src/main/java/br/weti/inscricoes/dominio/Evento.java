package br.weti.inscricoes.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.time.LocalDate;

@Entity
public class Evento {

    @Id
    @GeneratedValue
    private Long id;

    private String nome;
    private String local;
    private LocalDate dataInicio;
    private LocalDate dataFim;

    protected Evento() {
    }

    public Evento(String nome, String local, LocalDate dataInicio, LocalDate dataFim) {
        this.nome = nome;
        this.local = local;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getLocal() { return local; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
}
