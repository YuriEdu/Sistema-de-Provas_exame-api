package ifsertao.cs.exame_api.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ifsertao.cs.exame_api.model.Administrador;
import ifsertao.cs.exame_api.model.Aluno;
import ifsertao.cs.exame_api.model.Professor;
import ifsertao.cs.exame_api.model.Usuario;
import ifsertao.cs.exame_api.repository.AdministradorRepository;
import ifsertao.cs.exame_api.repository.AlunoRepository;
import ifsertao.cs.exame_api.repository.ProfessorRepository;

@Service 
public class UsuarioService {
    
    @Autowired 
    private AlunoRepository alunoRepository;

    @Autowired 
    private ProfessorRepository professorRepository;

    @Autowired 
    private AdministradorRepository administradorRepository;

    public Usuario registrarUsuario(RequestRegistroUsuario request){
        if ("ALUNO".equalsIgnoreCase(request.getTipo())){
            Aluno aluno = new Aluno();
            aluno.setNome(request.getNome());
            aluno.setCpf(request.getCpf());
            aluno.setEmail(request.getEmail());
            return alunoRepository.save(aluno);

        } else if ("PROFESSOR".equalsIgnoreCase(request.getTipo())){
            Professor professor = new Professor();
            professor.setNome(request.getNome());
            professor.setCpf(request.getCpf());
            professor.setEmail(request.getEmail());
            return professorRepository.save(professor);
        } else if ("ADMINISTRADOR".equalsIgnoreCase(request.getTipo())){
            Administrador admin = new Administrador();
            admin.setNome(request.getNome());
            admin.setCpf(request.getCpf());
            admin.setEmail(request.getEmail());
            return administradorRepository.save(admin);
        }

        throw new IllegalArgumentException("Tipo inválido: " + request.getTipo());
    }
}
