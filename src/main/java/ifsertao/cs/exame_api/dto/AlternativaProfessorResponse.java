package ifsertao.cs.exame_api.dto;

import ifsertao.cs.exame_api.model.Alternativa;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AlternativaProfessorResponse {

    private Long id;
    private String conteudo;
    private boolean correta;

    public static AlternativaProfessorResponse from(Alternativa alternativa) {
        return new AlternativaProfessorResponse(
                alternativa.getId(),
                alternativa.getConteudo(),
                alternativa.isCorreta()
        );
    }
}
