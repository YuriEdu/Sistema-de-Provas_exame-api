package ifsertao.cs.exame_api.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
public class RespostaProvaRequest {
    @NotEmpty(message = "É necessário responder pelo menos uma questão")
    @Valid
    private List<RespostaQuestaoRequest> respostas;
}
