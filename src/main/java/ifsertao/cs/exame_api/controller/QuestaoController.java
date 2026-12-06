package ifsertao.cs.exame_api.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ifsertao.cs.exame_api.dto.QuestaoProfessorResponse;
import ifsertao.cs.exame_api.dto.QuestaoRequest;
import ifsertao.cs.exame_api.service.QuestaoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/questoes")
@PreAuthorize("hasRole('PROFESSOR')")
public class QuestaoController {

    private final QuestaoService questaoService;

    public QuestaoController(QuestaoService questaoService) {
        this.questaoService = questaoService;
    }

    @GetMapping
    public ResponseEntity<List<QuestaoProfessorResponse>> listarQuestoes(
            @RequestParam(required = false) String busca,
            Principal principal) {
        List<QuestaoProfessorResponse> questoes = questaoService.listarQuestoesDoProfessor(principal.getName(), busca);
        return ResponseEntity.ok(questoes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuestaoProfessorResponse> buscarQuestao(
            @PathVariable Long id,
            Principal principal) {
        QuestaoProfessorResponse questao = questaoService.buscarPorId(id, principal.getName());
        return ResponseEntity.ok(questao);
    }

    @PostMapping
    public ResponseEntity<QuestaoProfessorResponse> criarQuestao(
            @RequestBody @Valid QuestaoRequest request,
            Principal principal) {
        QuestaoProfessorResponse criada = questaoService.criarQuestao(request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<QuestaoProfessorResponse> atualizarQuestao(
            @PathVariable Long id,
            @RequestBody @Valid QuestaoRequest request,
            Principal principal) {
        QuestaoProfessorResponse atualizada = questaoService.atualizarQuestao(id, request, principal.getName());
        return ResponseEntity.ok(atualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removerQuestao(
            @PathVariable Long id,
            Principal principal) {
        questaoService.removerQuestao(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
