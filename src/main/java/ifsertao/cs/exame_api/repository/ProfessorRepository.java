package ifsertao.cs.exame_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ifsertao.cs.exame_api.model.Professor;

public interface ProfessorRepository extends JpaRepository<Professor, Long> {
    Optional<Professor> findByEmail(String email);
    
    boolean existsByEmail(String email);
    
    boolean existsByCpf(String cpf);

    List<Professor> findAllByAtivoTrue();
}

