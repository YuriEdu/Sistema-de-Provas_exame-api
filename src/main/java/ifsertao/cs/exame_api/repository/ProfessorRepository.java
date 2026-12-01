package ifsertao.cs.exame_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ifsertao.cs.exame_api.model.Professor;

public interface ProfessorRepository extends JpaRepository<Professor, Long> {
}

