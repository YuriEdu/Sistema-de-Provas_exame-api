package ifsertao.cs.exame_api.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ifsertao.cs.exame_api.dto.RegistroUsuarioRequest;
import ifsertao.cs.exame_api.model.BaseUsuario;
import ifsertao.cs.exame_api.model.Usuario;
import ifsertao.cs.exame_api.service.UsuarioService;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {
    
    private final UsuarioService usuarioService;

    UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<ResponseUsuario>> listarUsuarios(){
        List<ResponseUsuario> usuarios = usuarioService.listarTodos();
        return ResponseEntity.ok(usuarios);
    }

    @PostMapping 
    public ResponseEntity<ResponseUsuario> criarUsuario(@RequestBody RegistroUsuarioRequest request){
        Usuario usuarioCriado = usuarioService.registrarUsuario(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ResponseUsuario(usuarioCriado.getId(), usuarioCriado.getNome(), usuarioCriado.getEmail(), usuarioCriado.getTipo(), usuarioCriado.isAtivo()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> removerUsuario(@PathVariable Long id){
        usuarioService.removerUsuario(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping
    public ResponseEntity<ResponseUsuario> atualizarUsuario(@RequestBody AtualizarUsuarioRequest request, Principal principal){
        ResponseUsuario atualizado = usuarioService.atualizarUsuario(principal.getName(), request);
        return ResponseEntity.ok(atualizado);
    }

    @PatchMapping("/professores/{id}/aprovar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> aprovarProfessor(@PathVariable Long id){
        usuarioService.aprovarProfessor(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/senha")
    public ResponseEntity<Void> alterarSenha(@RequestBody RequestAlterarSenha request, Principal principal){
        usuarioService.alterarSenha(principal.getName(), request.senhaAtual(), request.novaSenha());
        return ResponseEntity.noContent().build();
    }

    public record ResponseUsuario(
        Long id, 
        String nome, 
        String email, 
        String tipo, 
        boolean ativo
    ){
        public static ResponseUsuario from(BaseUsuario usuario){
            return new ResponseUsuario(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTipo(),
                usuario.isAtivo()
            );
        }
    }
    public record RequestAlterarSenha(String senhaAtual, String novaSenha){}
    public record AtualizarUsuarioRequest(String nome, String email){}
}
