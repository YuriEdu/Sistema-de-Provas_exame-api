
package ifsertao.cs.exame_api.bridge;

import java.util.List;

import ifsertao.cs.exame_api.model.Questao;

public class QuestaoAluno implements Questoes {

    private final List<Questao> questoes;

    public QuestaoAluno(List<Questao> questoes) {
        this.questoes = questoes;
    }

    @Override
    public void mostrarQuestoes() {

        int numero = 1;

        for (Questao questao : questoes) {

            System.out.println("Questão " + numero++);
            System.out.println(questao.getEnunciado());

            for (String alternativa : questao.retornarAlternativas()) {
                System.out.println(alternativa);
            }

            System.out.println("-------------------------");
        }
    }
}