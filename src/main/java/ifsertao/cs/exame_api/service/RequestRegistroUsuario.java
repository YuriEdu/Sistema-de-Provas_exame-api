package ifsertao.cs.exame_api.service;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class RequestRegistroUsuario {
    private String tipo;
    private String nome;
    private String cpf;
    private String email;
    private String senha;
}
