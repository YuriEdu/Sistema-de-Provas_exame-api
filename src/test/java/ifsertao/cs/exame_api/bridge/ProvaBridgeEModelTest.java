package ifsertao.cs.exame_api.bridge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.Map;

import org.junit.jupiter.api.Test;

import ifsertao.cs.exame_api.dto.ProvaAlunoResponse;
import ifsertao.cs.exame_api.dto.ProvaProfessorResponse;
import ifsertao.cs.exame_api.model.Alternativa;
import ifsertao.cs.exame_api.model.Prova;
import ifsertao.cs.exame_api.model.Questao;

class ProvaBridgeEModelTest {

    private Questao criarQuestaoExemplo(Long questaoId, Long idAltCorreta, Long idAltErrada) {
        Questao q = new Questao();
        q.setId(questaoId);
        q.setEnunciado("Qual padrão separa abstração da implementação?");

        Alternativa a1 = new Alternativa("Bridge", true, q);
        a1.setId(idAltCorreta);
        Alternativa a2 = new Alternativa("Singleton", false, q);
        a2.setId(idAltErrada);

        q.adicionarAlternativa(a1);
        q.adicionarAlternativa(a2);
        return q;
    }

    @Test
    void deveVerificarRespostaECorrigirProvaCorretamente() {
        Questao q1 = criarQuestaoExemplo(1L, 10L, 11L);
        Questao q2 = criarQuestaoExemplo(2L, 20L, 21L);

        assertTrue(q1.verificarResposta(10L));
        assertFalse(q1.verificarResposta(11L));
        assertFalse(q1.verificarResposta(null));

        Prova prova = new Prova();
        prova.setId(100L);
        prova.setTitulo("Prova de Padrões");
        prova.setDescricao("Avaliação de GoF");
        prova.setCodigo("ABCD1234");

        assertThrows(IllegalStateException.class, prova::liberarProva);

        prova.adicionarQuestao(q1);
        prova.adicionarQuestao(q1); // não deve duplicar
        prova.adicionarQuestao(q2);
        assertEquals(2, prova.getQuestoes().size());

        prova.liberarProva();
        assertTrue(prova.isDisponivel());

        int acertos = prova.corrigirProva(Map.of(1L, 10L, 2L, 21L));
        assertEquals(1, acertos);
    }

    @Test
    void provaBridgeDeveRetornarVisaoDistintaParaAlunoEProfessor() {
        Questao q1 = criarQuestaoExemplo(1L, 10L, 11L);

        Prova prova = new Prova();
        prova.setId(5L);
        prova.setTitulo("Simulado POO");
        prova.setDescricao("Descrição do simulado");
        prova.setCodigo("SIMU2026");
        prova.setDataCriacao(LocalDateTime.of(2026, 12, 6, 14, 0));
        prova.adicionarQuestao(q1);
        prova.liberarProva();

        ProvaAlunoResponse visaoAluno = new ProvaBridge<>(prova, new QuestaoAluno()).exibir();
        ProvaProfessorResponse visaoProfessor = new ProvaBridge<>(prova, new QuestaoProfessor()).exibir();

        assertEquals("SIMU2026", visaoAluno.getCodigo());
        assertEquals(1, visaoAluno.getQuestoes().size());
        assertEquals(2, visaoAluno.getQuestoes().get(0).getAlternativas().size());
        assertEquals("Bridge", visaoAluno.getQuestoes().get(0).getAlternativas().get(0).getConteudo());

        assertEquals("SIMU2026", visaoProfessor.getCodigo());
        assertTrue(visaoProfessor.isDisponivel());
        assertNotNull(visaoProfessor.getDataCriacao());
        assertTrue(visaoProfessor.getQuestoes().get(0).getAlternativas().get(0).isCorreta());
        assertFalse(visaoProfessor.getQuestoes().get(0).getAlternativas().get(1).isCorreta());
    }
}
