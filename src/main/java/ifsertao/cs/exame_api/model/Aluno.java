package ifsertao.cs.exame_api.model;

import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Getter 
@Setter 
@Entity
@Table(name = "alunos")
public class Aluno extends BaseUsuario {
    
    @Override
    public String getTipo(){
        return "Aluno";
    }
}
