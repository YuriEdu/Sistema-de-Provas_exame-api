package ifsertao.cs.exame_api.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QuestaoProfessorResponse {

    private Long id;
    private String enunciado;
    private List<AlternativaProfessorResponse> alternativas;
}
