package br.weti.inscricoes.repositorio;

import br.weti.inscricoes.dominio.Inscricao;
import br.weti.inscricoes.dominio.StatusInscricao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {

    List<Inscricao> findByAtividadeIdAndStatus(Long atividadeId, StatusInscricao status);

    List<Inscricao> findByAtividadeIdAndStatusOrderByDataHoraAscIdAsc(Long atividadeId, StatusInscricao status);

    Optional<Inscricao> findFirstByAtividadeIdAndStatusOrderByDataHoraAscIdAsc(
            Long atividadeId, StatusInscricao status);

    List<Inscricao> findByParticipanteIdAndStatus(Long participanteId, StatusInscricao status);

    List<Inscricao> findByParticipanteIdAndStatusIn(
            Long participanteId, Collection<StatusInscricao> statuses);

    long countByAtividadeIdAndStatus(Long atividadeId, StatusInscricao status);

    List<Inscricao> findByParticipanteId(Long participanteId);

    List<Inscricao> findByAtividadeEventoIdAndStatusOrderByParticipanteNomeAsc(
            Long eventoId, StatusInscricao status);
}
