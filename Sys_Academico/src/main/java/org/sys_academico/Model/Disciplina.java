package org.sys_academico.Model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "disciplina")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Disciplina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 500)
    private String descricao;

    // MUDANÇA CRÍTICA: EAGER para a TableView do JavaFX funcionar sem LazyException
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;

    // Relacionamento N:N com Professor (mantido como estava, só com inicialização segura)
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE})
    @JoinTable(
            name = "disciplina_professor",
            joinColumns = @JoinColumn(name = "disciplina_id"),
            inverseJoinColumns = @JoinColumn(name = "professor_id")
    )
    private List<Professor> professores = new ArrayList<>();

    // Construtor útil
    public Disciplina(String nome, String descricao, Curso curso) {
        this.nome = nome;
        this.descricao = descricao;
        this.curso = curso;
    }

    // Métodos auxiliares para manter consistência bidirecional (ótimo!)
    public void adicionarProfessor(Professor professor) {
        if (professor != null && !professores.contains(professor)) {
            professores.add(professor);
            professor.getDisciplinas().add(this);
        }
    }

    public void removerProfessor(Professor professor) {
        if (professor != null && professores.remove(professor)) {
            professor.getDisciplinas().remove(this);
        }
    }

    // toString melhorado (pra ficar lindo em ComboBox ou logs)
    @Override
    public String toString() {
        if (curso == null) {
            return nome + " (Sem curso)";
        }
        return nome + " - " + curso.getNome();
    }
}