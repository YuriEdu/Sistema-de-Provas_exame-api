package ifsertao.cs.exame_api.bridge;

import java.util.List;

import org.springframework.stereotype.Component;

import ifsertao.cs.exame_api.dto.AlternativaAlunoResponse;
import ifsertao.cs.exame_api.dto.ProvaAlunoResponse;
import ifsertao.cs.exame_api.dto.QuestaoAlunoResponse;
import ifsertao.cs.exame_api.model.Prova;
import ifsertao.cs.exame_api.model.Questao;

@Component
public class QuestaoAluno implements Questoes<QuestaoAlunoResponse, ProvaAlunoResponse> {

    @Override
    public QuestaoAlunoResponse formatarQuestao(Questao questao) {
        List<AlternativaAlunoResponse> alternativas = questao.getAlternativas() == null
                ? List.of()
                : questao.getAlternativas().stream()
                        .map(AlternativaAlunoResponse::from)
                        .toList();

        return new QuestaoAlunoResponse(
                questao.getId(),
                questao.getEnunciado(),
                alternativas
        );
    }

    @Override
    public ProvaAlunoResponse montarProva(Prova prova, List<QuestaoAlunoResponse> questoesFormatadas) {
        return new ProvaAlunoResponse(
                prova.getId(),
                prova.getTitulo(),
                prova.getDescricao(),
                prova.getCodigo(),
                questoesFormatadas
        );
    }
}
