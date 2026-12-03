package ifsertao.cs.exame_api.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProvaAlunoResponse {
    private Long id;
    private String titulo;
    private String descricao;
    private List<QuestaoAlunoResponse> questoes;
}
