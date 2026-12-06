package ifsertao.cs.exame_api.model;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter 
@MappedSuperclass 
public abstract class BaseUsuario implements Usuario, UserDetails {
    @Id 
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    
    private String nome;

    @Column(unique = true)
    private String cpf;

    @Column(unique = true)
    private String email;
    private String senha;
    private Boolean ativo = true;

    public BaseUsuario(){
    }

    public boolean isAtivo(){
        if (ativo == null){
            return false;
        }
        return ativo;
    }

    @Override 
    public Collection<? extends GrantedAuthority> getAuthorities(){
        String role = "ROLE_" + this.getClass().getSimpleName().toUpperCase();
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override 
    public String getPassword(){
        return this.senha;
    }

    @Override 
    public String getUsername(){
        return this.email;
    }

    @Override 
    public boolean isEnabled(){
        if (ativo == null){
            return false;
        }
        return this.ativo;
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }
}
