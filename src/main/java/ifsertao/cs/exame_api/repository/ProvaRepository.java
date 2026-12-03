package ifsertao.cs.exame_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ifsertao.cs.exame_api.model.Prova;

public interface ProvaRepository extends JpaRepository<Prova, Long> {
    
}
