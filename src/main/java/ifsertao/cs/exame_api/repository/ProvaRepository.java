package ifsertao.cs.exame_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ifsertao.cs.exame_api.model.Professor;
import ifsertao.cs.exame_api.model.Prova;

public interface ProvaRepository extends JpaRepository<Prova, Long> {

    List<Prova> findByProfessor(Professor professor);

    List<Prova> findByProfessorId(Long professorId);

    Optional<Prova> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    List<Prova> findByQuestoesId(Long questaoId);

    @Query("SELECT p FROM Prova p WHERE p.professor.id = :professorId AND " +
           "(LOWER(p.titulo) LIKE LOWER(CONCAT('%', :busca, '%')) OR " +
           "LOWER(p.codigo) LIKE LOWER(CONCAT('%', :busca, '%')))")
    List<Prova> buscarPorProfessorETermo(@Param("professorId") Long professorId, @Param("busca") String busca);
}
