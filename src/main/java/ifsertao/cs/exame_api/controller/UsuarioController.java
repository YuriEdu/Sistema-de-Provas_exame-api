package ifsertao.cs.exame_api.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ifsertao.cs.exame_api.model.Usuario;
import ifsertao.cs.exame_api.service.RequestRegistroUsuario;
import ifsertao.cs.exame_api.service.UsuarioService;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {
    
    private final UsuarioService usuarioService;

    UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping 
    public ResponseEntity<ResponseUsuario> criarUsuario(@RequestBody RequestRegistroUsuario request){
        Usuario usuarioCriado = usuarioService.registrarUsuario(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ResponseUsuario(usuarioCriado.getId(), usuarioCriado.getNome(), usuarioCriado.getEmail(), usuarioCriado.getTipo(), usuarioCriado.isAtivo()));
    }

    @PatchMapping("/senha")
    public ResponseEntity<Void> alterarSenha(@RequestBody RequestAlterarSenha request, Principal principal){
        usuarioService.alterarSenha(principal.getName(), request.senhaAtual(), request.novaSenha());
        return ResponseEntity.noContent().build();
    }


    public record ResponseUsuario(Long id, String nome, String email, String tipo, boolean ativo){}
    public record RequestAlterarSenha(String senhaAtual, String novaSenha){}
}
