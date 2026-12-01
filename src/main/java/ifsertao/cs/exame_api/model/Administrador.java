package ifsertao.cs.exame_api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
@Entity
@Table(name = "administradores")
public class Administrador extends BaseUsuario {
    
    @Override 
    public String getTipo(){
        return "Administrador";
    }
}
