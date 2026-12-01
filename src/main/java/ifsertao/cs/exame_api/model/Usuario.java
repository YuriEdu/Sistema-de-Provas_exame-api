package ifsertao.cs.exame_api.model;

public interface Usuario {
    Long getId();
    String getNome();
    String getCpf();
    String getEmail();
    String getTipo();
    boolean isAtivo();
}
