package ifsertao.cs.exame_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ifsertao.cs.exame_api.model.Aluno;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {
}
