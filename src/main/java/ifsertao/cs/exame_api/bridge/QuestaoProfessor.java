package ifsertao.cs.exame_api.bridge;

import java.util.List;

import org.springframework.stereotype.Component;

import ifsertao.cs.exame_api.dto.AlternativaProfessorResponse;
import ifsertao.cs.exame_api.dto.ProvaProfessorResponse;
import ifsertao.cs.exame_api.dto.QuestaoProfessorResponse;
import ifsertao.cs.exame_api.model.Prova;
import ifsertao.cs.exame_api.model.Questao;

@Component
public class QuestaoProfessor implements Questoes<QuestaoProfessorResponse, ProvaProfessorResponse> {

    @Override
    public QuestaoProfessorResponse formatarQuestao(Questao questao) {
        List<AlternativaProfessorResponse> alternativas = questao.getAlternativas() == null
                ? List.of()
                : questao.getAlternativas().stream()
                        .map(AlternativaProfessorResponse::from)
                        .toList();

        return new QuestaoProfessorResponse(
                questao.getId(),
                questao.getEnunciado(),
                alternativas
        );
    }

    @Override
    public ProvaProfessorResponse montarProva(Prova prova, List<QuestaoProfessorResponse> questoesFormatadas) {
        return new ProvaProfessorResponse(
                prova.getId(),
                prova.getTitulo(),
                prova.getDescricao(),
                prova.getCodigo(),
                prova.getDataCriacao(),
                prova.isDisponivel(),
                questoesFormatadas
        );
    }
}
