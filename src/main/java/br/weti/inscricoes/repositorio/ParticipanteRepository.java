package br.weti.inscricoes.repositorio;

import br.weti.inscricoes.dominio.Participante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ParticipanteRepository extends JpaRepository<Participante, Long> {

    Optional<Participante> findByEmailIgnoreCase(String email);
}
