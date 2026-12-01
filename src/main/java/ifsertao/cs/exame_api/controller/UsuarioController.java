package ifsertao.cs.exame_api.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ifsertao.cs.exame_api.model.Usuario;
import ifsertao.cs.exame_api.service.RequestRegistroUsuario;
import ifsertao.cs.exame_api.service.UsuarioService;

@RestController
@RequestMapping("/users")
public class UsuarioController {
    
    @Autowired 
    private UsuarioService usuarioService;

    @PostMapping 
    public ResponseEntity<Usuario> criarUsuario(@RequestBody RequestRegistroUsuario request){
        Usuario usuarioCriado = usuarioService.registrarUsuario(request);
        return ResponseEntity.ok(usuarioCriado);
    }
}
