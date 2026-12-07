package ifsertao.cs.exame_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ifsertao.cs.exame_api.model.Aluno;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {
    Optional<Aluno> findByEmail(String email);
    
    boolean existsByEmail(String email);
    
    boolean existsByCpf(String cpf);

    List<Aluno> findAllByAtivoTrue();
}
