package ifsertao.cs.exame_api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
public class RespostaQuestaoResponse {
    private Long questaoId;
    private String enunciadoQuestao;
    private Long alternativaEscolhidaId;
    private String conteudoAlternativaEscolhida;
    private boolean acertou;
}
