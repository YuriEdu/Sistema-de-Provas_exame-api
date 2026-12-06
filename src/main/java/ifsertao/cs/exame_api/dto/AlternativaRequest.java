package ifsertao.cs.exame_api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AlternativaRequest {

    @NotBlank(message = "O conteúdo da alternativa é obrigatório")
    private String conteudo;

    private boolean correta;
}
