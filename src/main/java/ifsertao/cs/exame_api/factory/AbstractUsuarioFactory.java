package ifsertao.cs.exame_api.factory;

import ifsertao.cs.exame_api.dto.RegistroUsuarioRequest;
import ifsertao.cs.exame_api.model.BaseUsuario;
import ifsertao.cs.exame_api.model.Usuario;

public abstract class AbstractUsuarioFactory {
    public Usuario registrar(RegistroUsuarioRequest request, String senhaCriptografada){
        BaseUsuario usuario = criarInstancia();
        usuario.setNome(request.getNome());
        usuario.setCpf(request.getCpf());
        usuario.setEmail(request.getEmail());
        usuario.setSenha(senhaCriptografada);
        return salvar(usuario);
    }

    public abstract String getTipoSuportado();
    protected abstract BaseUsuario criarInstancia(); // Factory Method
    protected abstract Usuario salvar(BaseUsuario usuario);
}
