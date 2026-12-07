package ifsertao.cs.exame_api.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ifsertao.cs.exame_api.dto.RespostaProvaResponse;
import ifsertao.cs.exame_api.service.RespostaProvaService;

@RestController 
@RequestMapping("/respostas-provas")
public class RespostaProvaController {
    private final RespostaProvaService respostaProvaService;

    public RespostaProvaController(RespostaProvaService respostaProvaService){
        this.respostaProvaService = respostaProvaService;
    }

    @GetMapping("/provas/codigo/{codigo}")
    @PreAuthorize("hasRole('ALUNO')")
    public ResponseEntity<RespostaProvaResponse> buscarResposta(@PathVariable String codigo, Principal principal){
        RespostaProvaResponse response = respostaProvaService.buscarMinhaResposta(codigo, principal.getName());
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('ALUNO')")
    public ResponseEntity<List<RespostaProvaResponse>> listarRespostas(Principal principal){
        List<RespostaProvaResponse> listaRespostas = respostaProvaService.listarMinhasRespostas(principal.getName());
        return ResponseEntity.ok(listaRespostas);
    }
}
