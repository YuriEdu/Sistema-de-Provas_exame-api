package ifsertao.cs.exame_api.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ifsertao.cs.exame_api.dto.RespostaProvaRequest;
import ifsertao.cs.exame_api.dto.RespostaProvaResponse;
import ifsertao.cs.exame_api.dto.RespostaQuestaoRequest;
import ifsertao.cs.exame_api.dto.RespostaQuestaoResponse;
import ifsertao.cs.exame_api.dto.ResultadoAlunoResponse;
import ifsertao.cs.exame_api.model.Alternativa;
import ifsertao.cs.exame_api.model.Aluno;
import ifsertao.cs.exame_api.model.Professor;
import ifsertao.cs.exame_api.model.Prova;
import ifsertao.cs.exame_api.model.Questao;
import ifsertao.cs.exame_api.model.RespostaProva;
import ifsertao.cs.exame_api.model.RespostaQuestao;
import ifsertao.cs.exame_api.repository.AlunoRepository;
import ifsertao.cs.exame_api.repository.ProfessorRepository;
import ifsertao.cs.exame_api.repository.ProvaRepository;
import ifsertao.cs.exame_api.repository.RespostaProvaRepository;

@Service
public class RespostaProvaService {
    private final RespostaProvaRepository respostaProvaRepository;
    private final ProvaRepository provaRepository;
    private final AlunoRepository alunoRepository;
    private final ProfessorRepository professorRepository;

    public RespostaProvaService(RespostaProvaRepository respostaProvaRepository,
                                ProvaRepository provaRepository,
                                AlunoRepository alunoRepository,
                                ProfessorRepository professorRepository
    ){
        this.respostaProvaRepository = respostaProvaRepository;
        this.provaRepository = provaRepository;
        this.alunoRepository = alunoRepository;
        this.professorRepository = professorRepository;
    }

    @Transactional 
    public RespostaProvaResponse submeterProva(String codigoProva, RespostaProvaRequest request, String emailAluno) {
        Aluno aluno = obterAlunoAutenticado(emailAluno);
        Prova prova = obterProvaPorCodigo(codigoProva);

        if (!prova.isDisponivel()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Esta prova não está disponível para realização");
        }

        if (respostaProvaRepository.existsByProvaIdAndAlunoId(prova.getId(), aluno.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Você já submeteu respostas para esta prova");
        }

        Set<Long> questoesRespondidasIds = new HashSet<>();
        Map<Long, Long> respostasPorQuestao = new HashMap<>();

        RespostaProva respostaProva = new RespostaProva();
        respostaProva.setProva(prova);
        respostaProva.setAluno(aluno);
        respostaProva.setDataResolucao(LocalDateTime.now());

        for (RespostaQuestaoRequest item : request.getRespostas()) {
            if (!questoesRespondidasIds.add(item.getQuestaoId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "A questão de id " + item.getQuestaoId() + " foi enviada mais de uma vez");
            }

            Questao questao = prova.getQuestoes().stream()
                    .filter(q -> Objects.equals(q.getId(), item.getQuestaoId()))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "A questão de id " + item.getQuestaoId() + " não pertence a esta prova"));

            Alternativa alternativaEscolhida = null;
            if (item.getAlternativaId() != null) {
                alternativaEscolhida = questao.getAlternativas().stream()
                        .filter(alt -> Objects.equals(alt.getId(), item.getAlternativaId()))
                        .findFirst()
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.BAD_REQUEST, "A alternativa informada não pertence à questão de id " + questao.getId()));

                respostasPorQuestao.put(questao.getId(), alternativaEscolhida.getId());
            }

            RespostaQuestao respostaQuestao = new RespostaQuestao();
            respostaQuestao.setQuestao(questao);
            respostaQuestao.setAlternativa(alternativaEscolhida);
            respostaProva.adicionarRespostaQuestao(respostaQuestao);
        }

        int pontuacao = prova.corrigirProva(respostasPorQuestao);
        respostaProva.setPontuacao(pontuacao);

        RespostaProva salva = respostaProvaRepository.save(respostaProva);
        return toResponse(salva);
    }

    @Transactional(readOnly = true)
    public RespostaProvaResponse buscarMinhaResposta(String codigoProva, String emailAluno){
        Aluno aluno = obterAlunoAutenticado(emailAluno);
        Prova prova = obterProvaPorCodigo(codigoProva.trim().toUpperCase());

        RespostaProva respostaProva = respostaProvaRepository.findByProvaIdAndAlunoId(prova.getId(), aluno.getId())
                                        .orElseThrow(() -> new ResponseStatusException(
                                            HttpStatus.NOT_FOUND,
                                            "Você ainda não respondeu a esta prova"));
        
        return toResponse(respostaProva);
    }

    @Transactional(readOnly = true)
    public List<RespostaProvaResponse> listarMinhasRespostas(String emailAluno){
        Aluno aluno = obterAlunoAutenticado(emailAluno);

        List<RespostaProva> respostas = respostaProvaRepository.findByAlunoId(aluno.getId());

        return respostas.stream().map(this::toResponse).toList();
    }

    private Aluno obterAlunoAutenticado(String emailAluno){
        return alunoRepository.findByEmail(emailAluno)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Apenas alunos podem responder provas"));
    }

    private Prova obterProvaPorCodigo(String codigoProva){
        if (codigoProva == null || codigoProva.isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O código de prova é obrigatório");
        }
        return provaRepository.findByCodigo(codigoProva.trim().toUpperCase())
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "A prova não foi encontrada"));
    }

    @Transactional(readOnly = true)
    public List<ResultadoAlunoResponse> listarResultadosDaProva(String codigoProva, String emailProfessor){
        Professor professor = professorRepository.findByEmail(emailProfessor)
                                .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.FORBIDDEN,
                                    "Você não tem as permissões necessárias para essa ação"));

        Prova prova = obterProvaPorCodigo(codigoProva);

        if (prova.getProfessor() == null || !Objects.equals(prova.getProfessor().getId(), professor.getId())){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não é responsável por essa prova");
        }

        List<RespostaProva> entregas = respostaProvaRepository.findByProvaIdOrderByPontuacaoDesc(prova.getId());

        int totalQuestoes = prova.getQuestoes() != null ? prova.getQuestoes().size() : 0;

        return entregas.stream()
                .map(entrega -> {
                    List<RespostaQuestaoResponse> itens = mapearItensResposta(entrega);
                    int acertos = (int) itens.stream()
                            .filter(RespostaQuestaoResponse::isAcertou)
                            .count();
                    Aluno aluno = entrega.getAluno();

                    return new ResultadoAlunoResponse(
                            aluno.getId(),
                            aluno.getNome(),
                            aluno.getEmail(),
                            entrega.getId(),
                            entrega.getDataResolucao(),
                            acertos,
                            totalQuestoes,
                            entrega.getPontuacao(),
                            itens
                    );
                })
                .toList();
    }

    private List<RespostaQuestaoResponse> mapearItensResposta(RespostaProva resposta){
        List<RespostaQuestaoResponse> itensResponse = resposta.getRespostas().stream()
        .map(rq -> {
            Questao questao = rq.getQuestao();
            Alternativa alternativa = rq.getAlternativa();

            Long alternativaId = alternativa != null ? alternativa.getId() : null;
            String conteudoAlternativa = alternativa != null ? alternativa.getConteudo() : null;
            boolean acertou = alternativa != null && questao.verificarResposta(alternativa.getId());

            return new RespostaQuestaoResponse(
                    questao.getId(),
                    questao.getEnunciado(),
                    alternativaId,
                    conteudoAlternativa,
                    acertou
            );
        })
        .toList();

        return itensResponse;
    }

    private RespostaProvaResponse toResponse(RespostaProva resposta) {
        List<RespostaQuestaoResponse> itensResponse = mapearItensResposta(resposta);

        Prova prova = resposta.getProva();
        int totalQuestoes = prova.getQuestoes() != null ? prova.getQuestoes().size() : 0;

        return new RespostaProvaResponse(
                resposta.getId(),
                prova.getId(),
                prova.getTitulo(),
                prova.getCodigo(),
                resposta.getPontuacao(),
                totalQuestoes,
                resposta.getDataResolucao(),
                itensResponse
        );
    }
}
