package ifsertao.cs.exame_api.service;

import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ifsertao.cs.exame_api.bridge.QuestaoProfessor;
import ifsertao.cs.exame_api.dto.AlternativaRequest;
import ifsertao.cs.exame_api.dto.QuestaoProfessorResponse;
import ifsertao.cs.exame_api.dto.QuestaoRequest;
import ifsertao.cs.exame_api.model.Alternativa;
import ifsertao.cs.exame_api.model.Professor;
import ifsertao.cs.exame_api.model.Prova;
import ifsertao.cs.exame_api.model.Questao;
import ifsertao.cs.exame_api.repository.ProfessorRepository;
import ifsertao.cs.exame_api.repository.ProvaRepository;
import ifsertao.cs.exame_api.repository.QuestaoRepository;

@Service
public class QuestaoService {

    private final QuestaoRepository questaoRepository;
    private final ProvaRepository provaRepository;
    private final ProfessorRepository professorRepository;
    private final QuestaoProfessor questaoProfessorBridge;

    public QuestaoService(QuestaoRepository questaoRepository,
                          ProvaRepository provaRepository,
                          ProfessorRepository professorRepository,
                          QuestaoProfessor questaoProfessorBridge) {
        this.questaoRepository = questaoRepository;
        this.provaRepository = provaRepository;
        this.professorRepository = professorRepository;
        this.questaoProfessorBridge = questaoProfessorBridge;
    }

    @Transactional(readOnly = true)
    public List<QuestaoProfessorResponse> listarQuestoesDoProfessor(String emailProfessor, String busca) {
        Professor professor = obterProfessorAutenticado(emailProfessor);

        List<Questao> questoes;
        if (busca != null && !busca.isBlank()) {
            questoes = questaoRepository.buscarPorProfessorETermo(professor.getId(), busca.trim());
        } else {
            questoes = questaoRepository.findByProfessorId(professor.getId());
        }

        return questaoProfessorBridge.mostrarQuestoes(questoes);
    }

    @Transactional(readOnly = true)
    public QuestaoProfessorResponse buscarPorId(Long id, String emailProfessor) {
        Professor professor = obterProfessorAutenticado(emailProfessor);
        Questao questao = obterQuestaoDoProfessor(id, professor);

        return questaoProfessorBridge.formatarQuestao(questao);
    }

    @Transactional
    public QuestaoProfessorResponse criarQuestao(QuestaoRequest request, String emailProfessor) {
        validarDadosQuestao(request);
        Professor professor = obterProfessorAutenticado(emailProfessor);

        Questao questao = new Questao();
        questao.setEnunciado(request.getEnunciado().trim());
        questao.setProfessor(professor);

        for (AlternativaRequest altReq : request.getAlternativas()) {
            Alternativa alternativa = new Alternativa(
                    altReq.getConteudo().trim(),
                    altReq.isCorreta(),
                    questao
            );
            questao.adicionarAlternativa(alternativa);
        }

        Questao salva = questaoRepository.save(questao);
        return questaoProfessorBridge.formatarQuestao(salva);
    }

    @Transactional
    public QuestaoProfessorResponse atualizarQuestao(Long id, QuestaoRequest request, String emailProfessor) {
        validarDadosQuestao(request);
        Professor professor = obterProfessorAutenticado(emailProfessor);
        Questao questao = obterQuestaoDoProfessor(id, professor);

        questao.setEnunciado(request.getEnunciado().trim());
        questao.getAlternativas().clear();

        for (AlternativaRequest altReq : request.getAlternativas()) {
            Alternativa alternativa = new Alternativa(
                    altReq.getConteudo().trim(),
                    altReq.isCorreta(),
                    questao
            );
            questao.adicionarAlternativa(alternativa);
        }

        Questao atualizada = questaoRepository.save(questao);
        return questaoProfessorBridge.formatarQuestao(atualizada);
    }

    @Transactional
    public void removerQuestao(Long id, String emailProfessor) {
        Professor professor = obterProfessorAutenticado(emailProfessor);
        Questao questao = obterQuestaoDoProfessor(id, professor);

        List<Prova> provasVinculadas = provaRepository.findByQuestoesId(questao.getId());
        for (Prova prova : provasVinculadas) {
            prova.removerQuestao(questao);
        }
        if (!provasVinculadas.isEmpty()) {
            provaRepository.saveAll(provasVinculadas);
        }

        questaoRepository.delete(questao);
    }

    private Professor obterProfessorAutenticado(String emailProfessor) {
        return professorRepository.findByEmail(emailProfessor)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Apenas professores cadastrados podem gerenciar questões"));
    }

    private Questao obterQuestaoDoProfessor(Long questaoId, Professor professor) {
        Questao questao = questaoRepository.findById(questaoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Questão não encontrada"));

        if (questao.getProfessor() == null
                || !Objects.equals(questao.getProfessor().getId(), professor.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Você não tem permissão para acessar ou alterar esta questão");
        }

        return questao;
    }

    private void validarDadosQuestao(QuestaoRequest request) {
        if (request == null || request.getEnunciado() == null || request.getEnunciado().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O enunciado é obrigatório");
        }
        if (request.getAlternativas() == null || request.getAlternativas().size() < 2) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A questão deve possuir pelo menos 2 alternativas");
        }
        if (!request.isExatamenteUmaCorreta()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A questão deve possuir exatamente uma alternativa correta");
        }
    }
}
