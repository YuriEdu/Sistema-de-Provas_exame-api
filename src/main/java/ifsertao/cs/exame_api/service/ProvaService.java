package ifsertao.cs.exame_api.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ifsertao.cs.exame_api.bridge.ProvaBridge;
import ifsertao.cs.exame_api.bridge.QuestaoAluno;
import ifsertao.cs.exame_api.bridge.QuestaoProfessor;
import ifsertao.cs.exame_api.dto.ProvaAlunoResponse;
import ifsertao.cs.exame_api.dto.ProvaProfessorResponse;
import ifsertao.cs.exame_api.dto.ProvaRequest;
import ifsertao.cs.exame_api.model.Professor;
import ifsertao.cs.exame_api.model.Prova;
import ifsertao.cs.exame_api.model.Questao;
import ifsertao.cs.exame_api.repository.ProfessorRepository;
import ifsertao.cs.exame_api.repository.ProvaRepository;
import ifsertao.cs.exame_api.repository.QuestaoRepository;

@Service
public class ProvaService {

    private final ProvaRepository provaRepository;
    private final QuestaoRepository questaoRepository;
    private final ProfessorRepository professorRepository;
    private final QuestaoProfessor questaoProfessorBridge;
    private final QuestaoAluno questaoAlunoBridge;

    public ProvaService(ProvaRepository provaRepository,
                        QuestaoRepository questaoRepository,
                        ProfessorRepository professorRepository,
                        QuestaoProfessor questaoProfessorBridge,
                        QuestaoAluno questaoAlunoBridge) {
        this.provaRepository = provaRepository;
        this.questaoRepository = questaoRepository;
        this.professorRepository = professorRepository;
        this.questaoProfessorBridge = questaoProfessorBridge;
        this.questaoAlunoBridge = questaoAlunoBridge;
    }

    @Transactional(readOnly = true)
    public List<ProvaProfessorResponse> listarProvasDoProfessor(String emailProfessor, String busca) {
        Professor professor = obterProfessorAutenticado(emailProfessor);

        List<Prova> provas;
        if (busca != null && !busca.isBlank()) {
            provas = provaRepository.buscarPorProfessorETermo(professor.getId(), busca.trim());
        } else {
            provas = provaRepository.findByProfessorId(professor.getId());
        }

        return provas.stream()
                .map(prova -> new ProvaBridge<>(prova, questaoProfessorBridge).exibir())
                .toList();
    }

    @Transactional(readOnly = true)
    public ProvaProfessorResponse buscarPorId(Long id, String emailProfessor) {
        Professor professor = obterProfessorAutenticado(emailProfessor);
        Prova prova = obterProvaDoProfessor(id, professor);

        return new ProvaBridge<>(prova, questaoProfessorBridge).exibir();
    }

    @Transactional
    public ProvaProfessorResponse criarProva(ProvaRequest request, String emailProfessor) {
        validarDadosProva(request);
        Professor professor = obterProfessorAutenticado(emailProfessor);

        Prova prova = new Prova();
        prova.setTitulo(request.getTitulo().trim());
        prova.setDescricao(request.getDescricao().trim());
        prova.setCodigo(gerarCodigoUnico());
        prova.setDataCriacao(LocalDateTime.now());
        prova.setDisponivel(false);
        prova.setProfessor(professor);

        Prova salva = provaRepository.save(prova);
        return new ProvaBridge<>(salva, questaoProfessorBridge).exibir();
    }

    @Transactional
    public ProvaProfessorResponse atualizarProva(Long id, ProvaRequest request, String emailProfessor) {
        validarDadosProva(request);
        Professor professor = obterProfessorAutenticado(emailProfessor);
        Prova prova = obterProvaDoProfessor(id, professor);

        prova.setTitulo(request.getTitulo().trim());
        prova.setDescricao(request.getDescricao().trim());

        Prova atualizada = provaRepository.save(prova);
        return new ProvaBridge<>(atualizada, questaoProfessorBridge).exibir();
    }

    @Transactional
    public void removerProva(Long id, String emailProfessor) {
        Professor professor = obterProfessorAutenticado(emailProfessor);
        Prova prova = obterProvaDoProfessor(id, professor);

        if (prova.getQuestoes() != null) {
            prova.getQuestoes().clear();
        }
        provaRepository.delete(prova);
    }

    @Transactional
    public ProvaProfessorResponse adicionarQuestaoNaProva(Long provaId, Long questaoId, String emailProfessor) {
        if (questaoId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O id da questão é obrigatório");
        }

        Professor professor = obterProfessorAutenticado(emailProfessor);
        Prova prova = obterProvaDoProfessor(provaId, professor);

        Questao questao = questaoRepository.findById(questaoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Questão não encontrada"));

        if (questao.getProfessor() == null
                || !Objects.equals(questao.getProfessor().getId(), professor.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Você só pode vincular questões criadas por você");
        }

        prova.adicionarQuestao(questao);
        Prova salva = provaRepository.save(prova);
        return new ProvaBridge<>(salva, questaoProfessorBridge).exibir();
    }

    @Transactional
    public void removerQuestaoDaProva(Long provaId, Long questaoId, String emailProfessor) {
        Professor professor = obterProfessorAutenticado(emailProfessor);
        Prova prova = obterProvaDoProfessor(provaId, professor);

        Questao questaoVinculada = prova.getQuestoes() == null ? null :
                prova.getQuestoes().stream()
                        .filter(q -> Objects.equals(q.getId(), questaoId))
                        .findFirst()
                        .orElse(null);

        if (questaoVinculada == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "A questão informada não está vinculada a esta prova");
        }

        prova.removerQuestao(questaoVinculada);
        provaRepository.save(prova);
    }

    @Transactional
    public ProvaProfessorResponse liberarProva(Long provaId, String emailProfessor) {
        Professor professor = obterProfessorAutenticado(emailProfessor);
        Prova prova = obterProvaDoProfessor(provaId, professor);

        try {
            prova.liberarProva();
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        Prova salva = provaRepository.save(prova);
        return new ProvaBridge<>(salva, questaoProfessorBridge).exibir();
    }

    @Transactional(readOnly = true)
    public ProvaAlunoResponse buscarProvaPorCodigoParaAluno(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O código da prova é obrigatório");
        }

        Prova prova = provaRepository.findByCodigo(codigo.trim().toUpperCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prova não encontrada para o código informado"));

        if (!prova.isDisponivel()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Esta prova ainda não está disponível para realização");
        }

        return new ProvaBridge<>(prova, questaoAlunoBridge).exibir();
    }

    private Professor obterProfessorAutenticado(String emailProfessor) {
        return professorRepository.findByEmail(emailProfessor)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Apenas professores cadastrados podem gerenciar provas"));
    }

    private Prova obterProvaDoProfessor(Long provaId, Professor professor) {
        Prova prova = provaRepository.findById(provaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prova não encontrada"));

        if (prova.getProfessor() == null
                || !Objects.equals(prova.getProfessor().getId(), professor.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Você não tem permissão para acessar ou alterar esta prova");
        }

        return prova;
    }

    private void validarDadosProva(ProvaRequest request) {
        if (request == null || request.getTitulo() == null || request.getTitulo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O título da prova é obrigatório");
        }
        if (request.getDescricao() == null || request.getDescricao().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A descrição da prova é obrigatória");
        }
    }

    private String gerarCodigoUnico() {
        String codigo;
        do {
            codigo = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (provaRepository.existsByCodigo(codigo));
        return codigo;
    }
}
