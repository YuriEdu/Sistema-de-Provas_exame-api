package ifsertao.cs.exame_api.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QuestaoProfessorResponse {
    private Long id;
    private String enunciado;
    private String alternativaA;
    private String alternativaB;
    private String alternativaC;
    private String alternativaD;
    private boolean alternativaCorreta;
}
