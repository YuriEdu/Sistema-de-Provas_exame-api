package ifsertao.cs.exame_api.bridge;

import java.util.List;

import ifsertao.cs.exame_api.model.Prova;
import ifsertao.cs.exame_api.model.Questao;

public interface Questoes<Q, P> {

    Q formatarQuestao(Questao questao);

    default List<Q> mostrarQuestoes(List<Questao> questoes) {
        if (questoes == null) {
            return List.of();
        }
        return questoes.stream()
                .map(this::formatarQuestao)
                .toList();
    }

    P montarProva(Prova prova, List<Q> questoesFormatadas);
}
