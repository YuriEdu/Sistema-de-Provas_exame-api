package ifsertao.cs.exame_api.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
@Entity
@Table(name = "respostas_provas")
public class RespostaProva {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne 
    @JoinColumn(name = "id")
    private Prova prova;

    @OneToOne
    @JoinColumn(name = "id")
    private Aluno aluno;

    private int pontuacao;

    @Column(name = "data_resolucao", columnDefinition = "DATE")
    private Date dataResolucao;
    
    public RespostaProva(){};
}
