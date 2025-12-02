package org.sys_academico.Model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "turma")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Turma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 10)
    private String semestre; // ex: 2025.1

    @Column(nullable = false, length = 50)
    private String horario; // ex: Seg/Qua 19h-21h

    // MUDANÇA OBRIGATÓRIA: EAGER para funcionar na TableView do JavaFX
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "disciplina_id", nullable = false)
    private Disciplina disciplina;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "professor_id", nullable = false)
    private Professor professor;

    // Construtor útil
    public Turma(String semestre, String horario, Disciplina disciplina, Professor professor) {
        this.semestre = semestre;
        this.horario = horario;
        this.disciplina = disciplina;
        this.professor = professor;
    }

    // toString para exibir bonitinho em ComboBox ou logs
    @Override
    public String toString() {
        if (disciplina == null) {
            return semestre + " - (Sem disciplina) - " + horario;
        }
        return semestre + " - " + disciplina.getNome() + " (" + horario + ")";
    }
}