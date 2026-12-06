package ifsertao.cs.exame_api.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ifsertao.cs.exame_api.dto.ProvaAlunoResponse;
import ifsertao.cs.exame_api.dto.ProvaProfessorResponse;
import ifsertao.cs.exame_api.dto.ProvaRequest;
import ifsertao.cs.exame_api.dto.VincularQuestaoRequest;
import ifsertao.cs.exame_api.service.ProvaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/provas")
public class ProvaController {

    private final ProvaService provaService;

    public ProvaController(ProvaService provaService) {
        this.provaService = provaService;
    }

    @GetMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<List<ProvaProfessorResponse>> listarProvas(
            @RequestParam(required = false) String busca,
            Principal principal) {
        List<ProvaProfessorResponse> provas = provaService.listarProvasDoProfessor(principal.getName(), busca);
        return ResponseEntity.ok(provas);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<ProvaProfessorResponse> buscarProva(
            @PathVariable Long id,
            Principal principal) {
        ProvaProfessorResponse prova = provaService.buscarPorId(id, principal.getName());
        return ResponseEntity.ok(prova);
    }

    @PostMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<ProvaProfessorResponse> criarProva(
            @RequestBody @Valid ProvaRequest request,
            Principal principal) {
        ProvaProfessorResponse criada = provaService.criarProva(request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<ProvaProfessorResponse> atualizarProva(
            @PathVariable Long id,
            @RequestBody @Valid ProvaRequest request,
            Principal principal) {
        ProvaProfessorResponse atualizada = provaService.atualizarProva(id, request, principal.getName());
        return ResponseEntity.ok(atualizada);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<Void> removerProva(
            @PathVariable Long id,
            Principal principal) {
        provaService.removerProva(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/questoes")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<ProvaProfessorResponse> adicionarQuestao(
            @PathVariable Long id,
            @RequestBody @Valid VincularQuestaoRequest request,
            Principal principal) {
        ProvaProfessorResponse atualizada = provaService.adicionarQuestaoNaProva(
                id, request.getQuestaoId(), principal.getName());
        return ResponseEntity.ok(atualizada);
    }

    @DeleteMapping("/{id}/questoes/{questaoId}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<Void> removerQuestaoDaProva(
            @PathVariable Long id,
            @PathVariable Long questaoId,
            Principal principal) {
        provaService.removerQuestaoDaProva(id, questaoId, principal.getName());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/liberar")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<ProvaProfessorResponse> liberarProva(
            @PathVariable Long id,
            Principal principal) {
        ProvaProfessorResponse liberada = provaService.liberarProva(id, principal.getName());
        return ResponseEntity.ok(liberada);
    }

    @GetMapping("/codigo/{codigo}")
    @PreAuthorize("hasRole('ALUNO')")
    public ResponseEntity<ProvaAlunoResponse> acessarProvaPorCodigo(@PathVariable String codigo) {
        ProvaAlunoResponse prova = provaService.buscarProvaPorCodigoParaAluno(codigo);
        return ResponseEntity.ok(prova);
    }
}
