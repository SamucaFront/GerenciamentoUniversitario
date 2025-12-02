package model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Disciplina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String descricao;
    private Integer cargaHoraria;

    // N:1 com Curso (Lado Filho, não precisa de cascade)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;

    // N:N com Professor
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "professor_disciplina",
            joinColumns = @JoinColumn(name = "disciplina_id"),
            inverseJoinColumns = @JoinColumn(name = "professor_id")
    )
    private Set<Professor> professores = new HashSet<>();

    // 🛑 CASCADE DELETE: Remove as Turmas se a Disciplina for removida.
    @OneToMany(mappedBy = "disciplina", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Turma> turmas = new ArrayList<>();

    public Disciplina(String nome, Integer cargaHoraria, String descricao, Professor professor, Curso curso) {
        this.nome = nome;
        this.cargaHoraria = cargaHoraria;
        this.descricao = descricao;
        this.curso = curso;
        this.professores = new HashSet<>();
        if (professor != null) {
            this.professores.add(professor);
        }
    }

    // ✅ ADICIONADO: toString() personalizado para evitar LazyInitializationException
    @Override
    public String toString() {
        return nome; // Retorna apenas o nome, sem acessar coleções lazy ou relacionamentos
    }
}