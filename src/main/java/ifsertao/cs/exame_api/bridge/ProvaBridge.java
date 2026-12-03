
package ifsertao.cs.exame_api.bridge;

import ifsertao.cs.exame_api.model.Prova;

public class ProvaBridge {

    private final Prova prova;
    private final Questoes questoes;

    public ProvaBridge(Prova prova, Questoes questoes) {
        this.prova = prova;
        this.questoes = questoes;
    }

    public void exibir() {
        System.out.println("Prova: " + prova.getTitulo());
        System.out.println("Descrição: " + prova.getDescricao());

        questoes.mostrarQuestoes();
    }
}