package dao;

import model.Turma;
import utils.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class TurmaDAO {

    public void create(Turma turma) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(turma);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void update(Turma turma) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(turma);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void delete(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Turma t = em.find(Turma.class, id);
            if (t != null) em.remove(t);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Turma findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Turma.class, id);
        } finally {
            em.close();
        }
    }

    public List<Turma> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // 🛑 CORREÇÃO CRÍTICA: Usar JOIN FETCH para carregar Disciplina e Professor
            // Isso resolve a LazyInitializationException na TableView.
            TypedQuery<Turma> q = em.createQuery(
                    "SELECT t FROM Turma t JOIN FETCH t.disciplina d JOIN FETCH t.professor p",
                    Turma.class
            );
            return q.getResultList();
        } finally {
            em.close();
        }
    }
}