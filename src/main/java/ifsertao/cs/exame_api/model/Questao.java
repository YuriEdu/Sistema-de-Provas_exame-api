
package ifsertao.cs.exame_api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@Entity
@NoArgsConstructor
public class Questao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String enunciado;
    private String alternativaA;
    private String alternativaB;
    private String alternativaC;
    private String alternativaD;

    @Enumerated(EnumType.ORDINAL)
    private AlternativaCorreta respostaCorreta;

    @ManyToOne
    @JoinColumn(name = "prova_id")
    private Prova prova;

    public String[] retornarAlternativas() {
        return new String[] {
                alternativaA,
                alternativaB,
                alternativaC,
                alternativaD
        };
    }

    public enum AlternativaCorreta {
        A, B, C, D;
    }
}