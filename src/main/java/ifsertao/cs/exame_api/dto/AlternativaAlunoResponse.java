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
public class AlternativaAlunoResponse {

    private Long id;
    private String conteudo;

    public static AlternativaAlunoResponse from(Alternativa alternativa) {
        return new AlternativaAlunoResponse(
                alternativa.getId(),
                alternativa.getConteudo()
        );
    }
}
