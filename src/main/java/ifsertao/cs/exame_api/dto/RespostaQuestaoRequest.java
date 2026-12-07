package ifsertao.cs.exame_api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor 
@AllArgsConstructor 
public class RespostaQuestaoRequest {
    @NotNull(message = "A questão respondida deve ser identificada")
    private Long questaoId;

    private Long alternativaId;
}
