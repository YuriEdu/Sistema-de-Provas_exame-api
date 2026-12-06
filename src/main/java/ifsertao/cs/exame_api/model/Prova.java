
package ifsertao.cs.exame_api.model;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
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

    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @ManyToOne
    @JoinColumn(name = "professor_id")
    private Professor professor;

    @ManyToMany 
    @JoinTable(
        name = "questoes_prova",
        joinColumns = @JoinColumn(name = "prova_id", referencedColumnName = "id"),
        inverseJoinColumns = @JoinColumn(name = "questao_id", referencedColumnName = "id")
    )
    private List<Questao> questoes;

    /* Vou substituir esse relacionamento pra criar uma entidade inteira pra guardar a resolução de uma prova,
    porque aí dá pra guardar coisas como pontuação, data e afins
    @ManyToMany
    @JoinTable(
        name = "prova_aluno",
        joinColumns = @JoinColumn(name = "prova_id"),
        inverseJoinColumns = @JoinColumn(name = "aluno_id")
    )
    private List<Aluno> alunos;
    
    // E esse eu vou substituir para poder reutilizar uma questão em mais de uma prova
    @OneToMany(mappedBy = "prova", cascade = CascadeType.ALL)
    private List<Questao> questoes;
    */
}