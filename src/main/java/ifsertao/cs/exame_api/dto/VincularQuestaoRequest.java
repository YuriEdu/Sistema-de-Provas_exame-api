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
public class VincularQuestaoRequest {

    @NotNull(message = "O id da questão é obrigatório")
    private Long questaoId;
}
