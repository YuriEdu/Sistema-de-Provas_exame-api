package ifsertao.cs.exame_api.model;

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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class Questao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String enunciado;

    @ManyToOne
    @JoinColumn(name = "professor_id")
    private Professor professor;

    @OneToMany(mappedBy = "questao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Alternativa> alternativas = new ArrayList<>();

    public void adicionarAlternativa(Alternativa alternativa) {
        if (alternativa != null) {
            alternativa.setQuestao(this);
            this.alternativas.add(alternativa);
        }
    }

    public void removerAlternativa(Alternativa alternativa) {
        if (alternativa != null && this.alternativas.remove(alternativa)) {
            alternativa.setQuestao(null);
        }
    }

    public boolean verificarResposta(Long alternativaId) {
        if (alternativaId == null || alternativas == null) {
            return false;
        }
        return alternativas.stream()
                .anyMatch(alt -> Objects.equals(alt.getId(), alternativaId) && alt.isCorreta());
    }

    public Alternativa obterAlternativaCorreta() {
        if (alternativas == null) {
            return null;
        }
        return alternativas.stream()
                .filter(Alternativa::isCorreta)
                .findFirst()
                .orElse(null);
    }

    public String[] retornarAlternativas() {
        if (alternativas == null) {
            return new String[0];
        }
        return alternativas.stream()
                .map(Alternativa::getConteudo)
                .toArray(String[]::new);
    }
}
