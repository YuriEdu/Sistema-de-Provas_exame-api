package ifsertao.cs.exame_api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor 
@Entity
@Table(
    name = "respostas_questoes",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_resposta_prova_questao",
            columnNames = {"resposta_prova_id", "questao_id"}
        )
    }    
)
public class RespostaQuestao {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne 
    @JoinColumn(name = "resposta_prova_id", nullable = false)
    private RespostaProva respostaProva;

    @ManyToOne 
    @JoinColumn(name = "questao_id", nullable = false)
    private Questao questao;

    @ManyToOne
    @JoinColumn(name = "alternativa_id")
    private Alternativa alternativa;
}
