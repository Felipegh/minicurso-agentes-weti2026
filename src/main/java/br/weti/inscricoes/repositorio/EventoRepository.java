package br.weti.inscricoes.repositorio;

import br.weti.inscricoes.dominio.Evento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoRepository extends JpaRepository<Evento, Long> {
}
