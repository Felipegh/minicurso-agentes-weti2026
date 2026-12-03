package br.weti.inscricoes.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class Participante {

    @Id
    @GeneratedValue
    private Long id;

    private String nome;

    @Column(unique = true)
    private String email;

    private String instituicao;

    protected Participante() {
    }

    public Participante(String nome, String email, String instituicao) {
        this.nome = nome;
        this.email = email;
        this.instituicao = instituicao;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getInstituicao() { return instituicao; }
}
