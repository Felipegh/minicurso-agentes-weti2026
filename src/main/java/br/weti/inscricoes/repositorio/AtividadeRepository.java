package br.weti.inscricoes.repositorio;

import br.weti.inscricoes.dominio.Atividade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {

    List<Atividade> findByEventoIdOrderByInicio(Long eventoId);
}
