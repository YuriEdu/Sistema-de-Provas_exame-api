package ifsertao.cs.exame_api.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AutenticacaoService implements UserDetailsService {
    
    private final UsuarioService usuarioService;

    public AutenticacaoService(UsuarioService usuarioService){
        this.usuarioService = usuarioService;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        try {
            return usuarioService.buscarPorEmail(email);
        } catch (RuntimeException e){
            e.printStackTrace();
            throw new UsernameNotFoundException("Usuário não encontrado com o e-mail: " + email);
        }
    }

    
}
