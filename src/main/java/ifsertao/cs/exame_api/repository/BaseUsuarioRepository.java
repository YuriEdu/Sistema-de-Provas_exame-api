package ifsertao.cs.exame_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ifsertao.cs.exame_api.model.BaseUsuario;

public interface BaseUsuarioRepository extends JpaRepository<BaseUsuario, Long> {
    Optional<BaseUsuario> findByEmail(String email);
    
    boolean existsByEmail(String email);
    
    boolean existsByCpf(String cpf);
}
