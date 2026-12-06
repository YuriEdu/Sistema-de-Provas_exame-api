
package ifsertao.cs.exame_api.bridge;

import java.util.List;

import ifsertao.cs.exame_api.model.Questao;

public class QuestaoProfessor implements Questoes {

    private final List<Questao> questoes;

    public QuestaoProfessor(List<Questao> questoes) {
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

            var correta = questao.obterAlternativaCorreta();
            System.out.println("Resposta correta: "
                    + (correta != null ? correta.getConteudo() : ""));

            System.out.println("-------------------------");
        }
    }
}