package ifsertao.cs.exame_api.factory;

import org.springframework.stereotype.Component;

import ifsertao.cs.exame_api.model.Aluno;
import ifsertao.cs.exame_api.model.BaseUsuario;
import ifsertao.cs.exame_api.model.Usuario;
import ifsertao.cs.exame_api.repository.AlunoRepository;

@Component
public class AlunoFactory extends AbstractUsuarioFactory {
    
    private final AlunoRepository alunoRepository;

    public AlunoFactory(AlunoRepository alunoRepository){
        this.alunoRepository = alunoRepository;
    }

    @Override 
    public String getTipoSuportado() {
        return "ALUNO";
    }

    @Override
    protected BaseUsuario criarInstancia() {
        return new Aluno();
    }

    @Override
    protected Usuario salvar(BaseUsuario usuario) {
        return alunoRepository.save((Aluno) usuario);
    }
}
