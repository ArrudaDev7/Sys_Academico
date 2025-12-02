package org.sys_academico.Model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "professor")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Professor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(length = 100)
    private String formacao;

    // Lado INVERSE (não dono) do ManyToMany
    @ManyToMany(mappedBy = "professores", fetch = FetchType.LAZY)
    private List<Disciplina> disciplinas = new ArrayList<>();

    // Construtor útil
    public Professor(String nome, String email, String formacao) {
        this.nome = nome;
        this.email = email;
        this.formacao = formacao;
    }

    // MÉTODOS AUXILIARES BIDIRECIONAIS
    public void adicionarDisciplina(Disciplina disciplina) {
        if (disciplina != null && !this.disciplinas.contains(disciplina)) {
            this.disciplinas.add(disciplina);
            disciplina.adicionarProfessor(this);  // mantém os dois lados sincronizados
        }
    }

    public void removerDisciplina(Disciplina disciplina) {
        if (disciplina != null && this.disciplinas.remove(disciplina)) {
            disciplina.removerProfessor(this);    // mantém os dois lados sincronizados
        }
    }

    // toString bonito pra ComboBox e logs
    @Override
    public String toString() {
        return nome + " (" + email + ")";
    }
}