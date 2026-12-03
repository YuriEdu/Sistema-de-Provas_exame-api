package ifsertao.cs.exame_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ifsertao.cs.exame_api.model.Questao;

public interface QuestaoRepository extends JpaRepository<Questao, Long> {
    
}
