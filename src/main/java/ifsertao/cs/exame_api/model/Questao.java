
package ifsertao.cs.exame_api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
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
    private String respostaCorreta;

    @ManyToOne
    @JoinColumn(name = "prova_id")
    private Prova prova;

    public String[] getAlternativas() {
        return new String[] {
                alternativaA,
                alternativaB,
                alternativaC,
                alternativaD
        };
    }
}