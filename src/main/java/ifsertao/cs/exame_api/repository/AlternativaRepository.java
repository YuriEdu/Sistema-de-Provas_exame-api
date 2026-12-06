package ifsertao.cs.exame_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ifsertao.cs.exame_api.model.Alternativa;

public interface AlternativaRepository extends JpaRepository<Alternativa, Long> {

    List<Alternativa> findByQuestaoId(Long questaoId);
}
