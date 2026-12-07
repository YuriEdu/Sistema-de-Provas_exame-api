package ifsertao.cs.exame_api.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@Entity
@NoArgsConstructor 
@Table(
    name = "respostas_provas", 
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_prova_aluno",
            columnNames = {"prova_id", "aluno_id"}
        )
    }
)
public class RespostaProva {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne 
    @JoinColumn(name = "prova_id", nullable = false)
    private Prova prova;

    @ManyToOne
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    @OneToMany(mappedBy = "respostaProva", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RespostaQuestao> respostas = new ArrayList<>();

    private int pontuacao;

    @Column(name = "data_resolucao", nullable = false)
    private LocalDateTime dataResolucao = LocalDateTime.now();
    
    public void adicionarRespostaQuestao(RespostaQuestao respostaQuestao) {
        if (respostaQuestao == null) {
            return;
        }
        boolean jaVinculada = this.respostas.stream().anyMatch(q ->
                (q.getId() != null && Objects.equals(q.getId(), respostaQuestao.getId())) || q == respostaQuestao);
        if (!jaVinculada) {
            respostaQuestao.setRespostaProva(this);
            this.respostas.add(respostaQuestao);
        }
    }
}

