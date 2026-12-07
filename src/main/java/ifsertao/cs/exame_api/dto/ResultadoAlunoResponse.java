package ifsertao.cs.exame_api.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResultadoAlunoResponse {
    private Long alunoId;
    private String nomeAluno;
    private String emailAluno;
    private Long respostaProvaId;
    private LocalDateTime dataResolucao;
    private int acertos;
    private int totalQuestoes;
    private int pontuacao;
    private List<RespostaQuestaoResponse> respostas;
}
