package ifsertao.cs.exame_api.factory;

import org.springframework.stereotype.Component;

import ifsertao.cs.exame_api.model.Administrador;
import ifsertao.cs.exame_api.model.BaseUsuario;
import ifsertao.cs.exame_api.model.Usuario;
import ifsertao.cs.exame_api.repository.AdministradorRepository;

@Component
public class AdministradorFactory extends AbstractUsuarioFactory {
    private final AdministradorRepository administradorRepository;

    public AdministradorFactory(AdministradorRepository administradorRepository){
        this.administradorRepository = administradorRepository;
    }

    @Override
    public String getTipoSuportado() {
        return "ADMINISTRADOR";
    }

    @Override
    protected BaseUsuario criarInstancia() {
        return new Administrador();
    }

    @Override
    protected Usuario salvar(BaseUsuario usuario) {
        return administradorRepository.save((Administrador) usuario);
    }
}
