package org.sys_academico.Dao;

import jakarta.persistence.*;
import org.sys_academico.Model.Disciplina;
import org.sys_academico.Utils.JPAUtil;

import java.util.List;
import java.util.function.Consumer;

public class DisciplinaDAO {

    public void create(Disciplina disciplina) {
        execute(em -> em.persist(disciplina));
    }

    public void update(Disciplina disciplina) {
        execute(em -> em.merge(disciplina));
    }

    public void delete(Disciplina disciplina) {
        execute(em -> em.remove(em.merge(disciplina)));
    }

    public Disciplina findById(Long id) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.find(Disciplina.class, id);
        }
    }

    public List<Disciplina> findAll() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            TypedQuery<Disciplina> query = em.createQuery("SELECT d FROM Disciplina d", Disciplina.class);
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
            throw new RuntimeException("Erro na operação com Disciplina: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }
}