package org.sys_academico.Dao;

import jakarta.persistence.*;
import org.sys_academico.Model.Curso;
import org.sys_academico.Utils.JPAUtil;

import java.util.List;

public class CursoDAO {

    public void create(Curso curso) {
        execute(em -> em.persist(curso));
    }

    public void update(Curso curso) {
        execute(em -> em.merge(curso));
    }

    public void delete(Curso curso) {
        execute(em -> em.remove(em.merge(curso)));
    }

    public Curso findById(Long id) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.find(Curso.class, id);
        }
    }

    public List<Curso> findAll() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            TypedQuery<Curso> query = em.createQuery("SELECT c FROM Curso c", Curso.class);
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
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro na operação com Curso: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }
}