package ifsertao.cs.exame_api.service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.springframework.stereotype.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

import ifsertao.cs.exame_api.model.BaseUsuario;

@Service 
public class TokenService {
    private final String SECRET = "minha-chave-secreta-super-segura-123";

    public String gerarToken(BaseUsuario usuario){
        Algorithm algoritmo = Algorithm.HMAC256(SECRET);
        return JWT.create()
                .withIssuer("exame-api")
                .withSubject(usuario.getEmail())
                .withClaim("role", usuario.getAuthorities().iterator().next().getAuthority())
                .withExpiresAt(dataExpiracao())
                .sign(algoritmo);
    }

    public String validarTokenObterEmail(String token){
        Algorithm algoritmo = Algorithm.HMAC256(SECRET);
        return JWT.require(algoritmo)
                .withIssuer("exame-api")
                .build()
                .verify(token)
                .getSubject();
    }

    private Instant dataExpiracao(){
        return LocalDateTime.now().plusHours(4).toInstant(ZoneOffset.of("-03:00"));
    }
}
