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
public class RespostaProvaResponse {
    private Long respostaId;
    private Long provaId;
    private String tituloProva;
    private String codigoProva;
    private int pontuacao;
    private int totalQuestoes;
    private LocalDateTime dataResolucao;
    private List<RespostaQuestaoResponse> respostas;
}
