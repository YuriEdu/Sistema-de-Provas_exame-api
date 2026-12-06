package ifsertao.cs.exame_api.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProvaAlunoResponse {

    private Long id;
    private String titulo;
    private String descricao;
    private String codigo;
    private List<QuestaoAlunoResponse> questoes;
}
