package model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;
import java.util.ArrayList;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private Integer cargaHoraria;

    // 🛑 CASCADE DELETE: Remove a Disciplina se o Curso for removido.
    @OneToMany(mappedBy = "curso", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Disciplina> disciplinas = new ArrayList<>();

    // Construtor para criação/edição no Controller (ajuste conforme seu construtor real, se necessário)
    public Curso(String nome, Integer cargaHoraria) {
        this.nome = nome;
        this.cargaHoraria = cargaHoraria;
        this.disciplinas = new ArrayList<>();
    }

    // ✅ ADICIONADO: toString() personalizado para evitar LazyInitializationException
    @Override
    public String toString() {
        return nome; // Retorna apenas o nome, sem acessar a coleção lazy 'disciplinas'
    }
}