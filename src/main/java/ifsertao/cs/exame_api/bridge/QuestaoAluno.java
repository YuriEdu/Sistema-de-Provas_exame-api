
package ifsertao.cs.exame_api.bridge;

import ifsertao.cs.exame_api.model.Questao;
import java.util.List;

public class QuestaoAluno implements Questoes {

    private List<Questao> questoes;

    public QuestaoAluno(List<Questao> questoes) {
        this.questoes = questoes;
    }

    @Override
    public void mostrarQuestoes() {

        int numero = 1;

        for (Questao questao : questoes) {

            System.out.println("Questão " + numero++);
            System.out.println(questao.getEnunciado());

            for (String alternativa : questao.getAlternativas()) {
                System.out.println(alternativa);
            }

            System.out.println("-------------------------");
        }
    }
}