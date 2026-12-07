package ifsertao.cs.exame_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ifsertao.cs.exame_api.model.RespostaProva;

public interface RespostaProvaRepository extends JpaRepository<RespostaProva, Long> {
    boolean existsByProvaIdAndAlunoId(Long provaId, Long alunoId);

    Optional<RespostaProva> findByProvaIdAndAlunoId(Long provaId, Long alunoId);

    List<RespostaProva> findByAlunoId(Long alunoId);

    List<RespostaProva> findByProvaIdOrderByPontuacaoDesc(Long provaId);
}
