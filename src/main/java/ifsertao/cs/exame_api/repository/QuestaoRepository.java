package ifsertao.cs.exame_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ifsertao.cs.exame_api.model.Professor;
import ifsertao.cs.exame_api.model.Questao;

public interface QuestaoRepository extends JpaRepository<Questao, Long> {

    List<Questao> findByProfessor(Professor professor);

    List<Questao> findByProfessorId(Long professorId);

    @Query("SELECT q FROM Questao q WHERE q.professor.id = :professorId AND " +
           "(LOWER(q.enunciado) LIKE LOWER(CONCAT('%', :busca, '%')) OR " +
           "CAST(q.id AS string) LIKE CONCAT('%', :busca, '%'))")
    List<Questao> buscarPorProfessorETermo(@Param("professorId") Long professorId, @Param("busca") String busca);
}
