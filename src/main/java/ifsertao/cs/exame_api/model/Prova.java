package ifsertao.cs.exame_api.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class Prova {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(unique = true, nullable = false)
    private String codigo;

    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao = LocalDateTime.now();

    @Column(nullable = false)
    private boolean disponivel = false;

    @ManyToOne
    @JoinColumn(name = "professor_id")
    private Professor professor;

    @ManyToMany
    @JoinTable(
        name = "questoes_prova",
        joinColumns = @JoinColumn(name = "prova_id", referencedColumnName = "id"),
        inverseJoinColumns = @JoinColumn(name = "questao_id", referencedColumnName = "id")
    )
    private List<Questao> questoes = new ArrayList<>();

    @PrePersist
    protected void preencherPadroes() {
        if (this.dataCriacao == null) {
            this.dataCriacao = LocalDateTime.now();
        }
        if (this.codigo == null || this.codigo.isBlank()) {
            this.codigo = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        }
    }

    public void adicionarQuestao(Questao questao) {
        if (questao == null) {
            return;
        }
        if (this.questoes == null) {
            this.questoes = new ArrayList<>();
        }
        boolean jaVinculada = this.questoes.stream().anyMatch(q ->
                (q.getId() != null && Objects.equals(q.getId(), questao.getId())) || q == questao);
        if (!jaVinculada) {
            this.questoes.add(questao);
        }
    }

    public void removerQuestao(Questao questao) {
        if (questao == null || this.questoes == null) {
            return;
        }
        this.questoes.removeIf(q ->
                (q.getId() != null && Objects.equals(q.getId(), questao.getId())) || q == questao);
    }

    public void liberarProva() {
        if (this.questoes == null || this.questoes.isEmpty()) {
            throw new IllegalStateException("Não é possível liberar uma prova sem questões.");
        }
        this.disponivel = true;
    }

    public int corrigirProva(Map<Long, Long> respostasPorQuestao) {
        if (this.questoes == null || respostasPorQuestao == null) {
            return 0;
        }
        int acertos = 0;
        for (Questao questao : this.questoes) {
            Long alternativaEscolhidaId = respostasPorQuestao.get(questao.getId());
            if (questao.verificarResposta(alternativaEscolhidaId)) {
                acertos++;
            }
        }
        return acertos;
    }
}
