package ifsertao.cs.exame_api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import ifsertao.cs.exame_api.bridge.QuestaoProfessor;
import ifsertao.cs.exame_api.dto.AlternativaRequest;
import ifsertao.cs.exame_api.dto.QuestaoProfessorResponse;
import ifsertao.cs.exame_api.dto.QuestaoRequest;
import ifsertao.cs.exame_api.model.Professor;
import ifsertao.cs.exame_api.model.Prova;
import ifsertao.cs.exame_api.model.Questao;
import ifsertao.cs.exame_api.repository.ProfessorRepository;
import ifsertao.cs.exame_api.repository.ProvaRepository;
import ifsertao.cs.exame_api.repository.QuestaoRepository;

@ExtendWith(MockitoExtension.class)
class QuestaoServiceTest {

    @Mock
    private QuestaoRepository questaoRepository;

    @Mock
    private ProvaRepository provaRepository;

    @Mock
    private ProfessorRepository professorRepository;

    private QuestaoService questaoService;

    @BeforeEach
    void setUp() {
        questaoService = new QuestaoService(
                questaoRepository, provaRepository, professorRepository, new QuestaoProfessor());
    }

    @Test
    void deveCriarQuestaoQuandoPossuiExatamenteUmaAlternativaCorreta() {
        Professor prof = new Professor();
        prof.setId(1L);
        prof.setEmail("prof@exame.com");

        when(professorRepository.findByEmail("prof@exame.com")).thenReturn(Optional.of(prof));
        when(questaoRepository.save(any(Questao.class))).thenAnswer(inv -> {
            Questao q = inv.getArgument(0);
            q.setId(10L);
            return q;
        });

        QuestaoRequest req = new QuestaoRequest(
                "2 + 2 = ?",
                List.of(new AlternativaRequest("4", true), new AlternativaRequest("5", false))
        );

        QuestaoProfessorResponse res = questaoService.criarQuestao(req, "prof@exame.com");
        assertEquals(10L, res.getId());
        assertEquals(2, res.getAlternativas().size());
        assertTrue(res.getAlternativas().get(0).isCorreta());
    }

    @Test
    void deveRejeitarQuestaoComDuasAlternativasCorretas() {
        QuestaoRequest req = new QuestaoRequest(
                "Pergunta inválida",
                List.of(new AlternativaRequest("A", true), new AlternativaRequest("B", true))
        );

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> questaoService.criarQuestao(req, "prof@exame.com")
        );
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void deveBloquearAcessoDeOutroProfessorEDesvincularProvasAoRemover() {
        Professor dono = new Professor();
        dono.setId(1L);
        dono.setEmail("dono@exame.com");

        Professor outro = new Professor();
        outro.setId(2L);
        outro.setEmail("outro@exame.com");

        Questao questao = new Questao();
        questao.setId(50L);
        questao.setEnunciado("Questão do dono");
        questao.setProfessor(dono);

        when(professorRepository.findByEmail("outro@exame.com")).thenReturn(Optional.of(outro));
        when(questaoRepository.findById(50L)).thenReturn(Optional.of(questao));

        ResponseStatusException forbidden = assertThrows(
                ResponseStatusException.class,
                () -> questaoService.buscarPorId(50L, "outro@exame.com")
        );
        assertEquals(HttpStatus.FORBIDDEN, forbidden.getStatusCode());

        Prova prova = new Prova();
        prova.setId(99L);
        prova.adicionarQuestao(questao);

        when(professorRepository.findByEmail("dono@exame.com")).thenReturn(Optional.of(dono));
        when(provaRepository.findByQuestoesId(50L)).thenReturn(List.of(prova));

        questaoService.removerQuestao(50L, "dono@exame.com");

        assertTrue(prova.getQuestoes().isEmpty());
        verify(provaRepository).saveAll(List.of(prova));
        verify(questaoRepository).delete(questao);
    }
}
