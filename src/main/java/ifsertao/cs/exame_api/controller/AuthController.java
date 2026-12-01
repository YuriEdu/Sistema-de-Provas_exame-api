package ifsertao.cs.exame_api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ifsertao.cs.exame_api.model.BaseUsuario;
import ifsertao.cs.exame_api.service.TokenService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController 
@RequestMapping("/login")
public class AuthController {
    
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AuthController(AuthenticationManager authenticationManager, TokenService tokenService){
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @PostMapping
    public ResponseEntity<ResponseToken> efetuarLogin(@RequestBody RequestLogin dados){
        var authToken = new UsernamePasswordAuthenticationToken(dados.email(), dados.senha());
        
        var authentication = authenticationManager.authenticate(authToken);

        var usuario = (BaseUsuario) authentication.getPrincipal();
        String jwt = tokenService.gerarToken(usuario);

        return ResponseEntity.ok(new ResponseToken(jwt));
    }
    

    public record RequestLogin(String email, String senha){}
    public record ResponseToken(String token){}
}
