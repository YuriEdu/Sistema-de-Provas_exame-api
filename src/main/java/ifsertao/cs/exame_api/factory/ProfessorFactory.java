package ifsertao.cs.exame_api.factory;

import org.springframework.stereotype.Component;

import ifsertao.cs.exame_api.model.BaseUsuario;
import ifsertao.cs.exame_api.model.Professor;
import ifsertao.cs.exame_api.model.Usuario;
import ifsertao.cs.exame_api.repository.ProfessorRepository;

@Component
public class ProfessorFactory extends AbstractUsuarioFactory {
    private final ProfessorRepository professorRepository;

    public ProfessorFactory(ProfessorRepository professorRepository){
        this.professorRepository = professorRepository;
    }

    @Override
    public String getTipoSuportado() {
        return "PROFESSOR";
    }

    @Override
    protected BaseUsuario criarInstancia() {
        return new Professor();
    }

    @Override
    protected Usuario salvar(BaseUsuario usuario) {
        return professorRepository.save((Professor) usuario);
    }
}
