package ifsertao.cs.exame_api.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QuestaoRequest {

    @NotBlank(message = "O enunciado é obrigatório")
    private String enunciado;

    @NotEmpty(message = "A questão deve possuir alternativas")
    @Size(min = 2, message = "A questão deve possuir pelo menos 2 alternativas")
    @Valid
    private List<AlternativaRequest> alternativas;

    @JsonIgnore
    @AssertTrue(message = "A questão deve possuir exatamente uma alternativa correta")
    public boolean isExatamenteUmaCorreta() {
        if (alternativas == null || alternativas.isEmpty()) {
            return false;
        }
        long totalCorretas = alternativas.stream()
                .filter(alt -> alt != null && alt.isCorreta())
                .count();
        return totalCorretas == 1;
    }
}
