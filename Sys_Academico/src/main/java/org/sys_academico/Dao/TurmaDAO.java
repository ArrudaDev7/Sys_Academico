package org.sys_academico.Dao;

import jakarta.persistence.*;
import org.sys_academico.Model.Turma;
import org.sys_academico.Utils.JPAUtil;

import java.util.List;
import java.util.function.Consumer;

public class TurmaDAO {

    public void create(Turma turma) {
        execute(em -> em.persist(turma));
    }

    public void update(Turma turma) {
        execute(em -> em.merge(turma));
    }

    public void delete(Turma turma) {
        execute(em -> em.remove(em.merge(turma)));
    }

    public Turma findById(Long id) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.find(Turma.class, id);
        }
    }

    public List<Turma> findAll() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            TypedQuery<Turma> query = em.createQuery("SELECT t FROM Turma t", Turma.class);
            return query.getResultList();
        }
    }

    private void execute(Consumer<EntityManager> action) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            action.accept(em);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Erro na operação com Turma: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }
}