package ifsertao.cs.exame_api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import ifsertao.cs.exame_api.bridge.QuestaoAluno;
import ifsertao.cs.exame_api.bridge.QuestaoProfessor;
import ifsertao.cs.exame_api.dto.ProvaAlunoResponse;
import ifsertao.cs.exame_api.dto.ProvaProfessorResponse;
import ifsertao.cs.exame_api.dto.ProvaRequest;
import ifsertao.cs.exame_api.model.Alternativa;
import ifsertao.cs.exame_api.model.Professor;
import ifsertao.cs.exame_api.model.Prova;
import ifsertao.cs.exame_api.model.Questao;
import ifsertao.cs.exame_api.repository.ProfessorRepository;
import ifsertao.cs.exame_api.repository.ProvaRepository;
import ifsertao.cs.exame_api.repository.QuestaoRepository;

@ExtendWith(MockitoExtension.class)
class ProvaServiceTest {

    @Mock
    private ProvaRepository provaRepository;

    @Mock
    private QuestaoRepository questaoRepository;

    @Mock
    private ProfessorRepository professorRepository;

    private ProvaService provaService;

    @BeforeEach
    void setUp() {
        provaService = new ProvaService(
                provaRepository,
                questaoRepository,
                professorRepository,
                new QuestaoProfessor(),
                new QuestaoAluno()
        );
    }

    @Test
    void deveCriarProvaSemQuestoesComCodigoUnicoENaoDisponivel() {
        Professor prof = new Professor();
        prof.setId(1L);
        prof.setEmail("prof@exame.com");

        when(professorRepository.findByEmail("prof@exame.com")).thenReturn(Optional.of(prof));
        when(provaRepository.existsByCodigo(anyString())).thenReturn(false);
        when(provaRepository.save(any(Prova.class))).thenAnswer(inv -> {
            Prova p = inv.getArgument(0);
            p.setId(7L);
            return p;
        });

        ProvaProfessorResponse criada = provaService.criarProva(
                new ProvaRequest("Avaliação 1", "Conteúdo da unidade 1"),
                "prof@exame.com"
        );

        assertEquals(7L, criada.getId());
        assertNotNull(criada.getCodigo());
        assertEquals(8, criada.getCodigo().length());
        assertFalse(criada.isDisponivel());
        assertTrue(criada.getQuestoes().isEmpty());
    }

    @Test
    void deveVincularQuestaoLiberarProvaEPermitirAcessoPorCodigoAoAluno() {
        Professor prof = new Professor();
        prof.setId(1L);
        prof.setEmail("prof@exame.com");

        Prova prova = new Prova();
        prova.setId(7L);
        prova.setTitulo("Avaliação 1");
        prova.setDescricao("Unidade 1");
        prova.setCodigo("PROVA123");
        prova.setProfessor(prof);
        prova.setDisponivel(false);

        Questao questao = new Questao();
        questao.setId(20L);
        questao.setEnunciado("O que é REST?");
        questao.setProfessor(prof);
        questao.adicionarAlternativa(new Alternativa("Estilo arquitetural", true, questao));
        questao.adicionarAlternativa(new Alternativa("Banco de dados", false, questao));

        when(provaRepository.findByCodigo("PROVA123")).thenReturn(Optional.of(prova));

        // Antes de liberar, aluno não pode acessar
        ResponseStatusException bloqueada = assertThrows(
                ResponseStatusException.class,
                () -> provaService.buscarProvaPorCodigoParaAluno("prova123")
        );
        assertEquals(HttpStatus.FORBIDDEN, bloqueada.getStatusCode());

        // Sem questões, professor não pode liberar
        when(professorRepository.findByEmail("prof@exame.com")).thenReturn(Optional.of(prof));
        when(provaRepository.findById(7L)).thenReturn(Optional.of(prova));
        when(provaRepository.save(any(Prova.class))).thenAnswer(inv -> inv.getArgument(0));

        ResponseStatusException semQuestoes = assertThrows(
                ResponseStatusException.class,
                () -> provaService.liberarProva(7L, "prof@exame.com")
        );
        assertEquals(HttpStatus.BAD_REQUEST, semQuestoes.getStatusCode());

        // Vincula questão e libera
        when(questaoRepository.findById(20L)).thenReturn(Optional.of(questao));
        provaService.adicionarQuestaoNaProva(7L, 20L, "prof@exame.com");
        ProvaProfessorResponse liberada = provaService.liberarProva(7L, "prof@exame.com");
        assertTrue(liberada.isDisponivel());

        // Agora aluno acessa via Bridge sem gabarito
        ProvaAlunoResponse visaoAluno = provaService.buscarProvaPorCodigoParaAluno("prova123");
        assertEquals("PROVA123", visaoAluno.getCodigo());
        assertEquals(1, visaoAluno.getQuestoes().size());
        assertEquals("Estilo arquitetural", visaoAluno.getQuestoes().get(0).getAlternativas().get(0).getConteudo());
    }
}
