package org.sys_academico.Dao;

import jakarta.persistence.*;
import org.sys_academico.Model.Professor;
import org.sys_academico.Utils.JPAUtil;
import java.util.List;

public class ProfessorDAO {

    public void create(Professor professor) {
        execute(em -> em.persist(professor));
    }

    public void update(Professor professor) {
        execute(em -> em.merge(professor));
    }

    public void delete(Professor professor) {
        execute(em -> em.remove(em.merge(professor)));
    }

    public Professor findById(Long id) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.find(Professor.class, id);
        }
    }

    public List<Professor> findAll() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            TypedQuery<Professor> query = em.createQuery("SELECT p FROM Professor p", Professor.class);
            return query.getResultList();
        }
    }

    private void execute(java.util.function.Consumer<EntityManager> action) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            action.accept(em);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Erro na operação com Professor", e);
        } finally {
            em.close();
        }
    }
}