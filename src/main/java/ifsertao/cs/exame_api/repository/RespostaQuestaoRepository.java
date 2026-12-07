package ifsertao.cs.exame_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ifsertao.cs.exame_api.model.RespostaQuestao;

public interface RespostaQuestaoRepository extends JpaRepository<RespostaQuestao, Long> {
    
    List<RespostaQuestao> findByRespostaProvaId(Long respostaProvaId);
}
