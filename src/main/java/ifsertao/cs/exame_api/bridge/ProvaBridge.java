package ifsertao.cs.exame_api.bridge;

import java.util.List;

import ifsertao.cs.exame_api.model.Prova;

public class ProvaBridge<Q, P> {

    private final Prova prova;
    private final Questoes<Q, P> questoes;

    public ProvaBridge(Prova prova, Questoes<Q, P> questoes) {
        this.prova = prova;
        this.questoes = questoes;
    }

    public P exibir() {
        List<Q> questoesFormatadas = questoes.mostrarQuestoes(prova.getQuestoes());
        return questoes.montarProva(prova, questoesFormatadas);
    }
}
