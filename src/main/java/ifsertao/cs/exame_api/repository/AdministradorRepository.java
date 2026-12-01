package ifsertao.cs.exame_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ifsertao.cs.exame_api.model.Administrador;

public interface AdministradorRepository extends JpaRepository<Administrador, Long> {
}