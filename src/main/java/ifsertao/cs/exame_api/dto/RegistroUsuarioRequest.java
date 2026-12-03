package ifsertao.cs.exame_api.dto;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class RegistroUsuarioRequest {
    private String tipo;
    private String nome;
    private String cpf;
    private String email;
    private String senha;
}
