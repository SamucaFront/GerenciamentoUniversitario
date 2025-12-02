package dao;

import model.Disciplina;
import utils.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class DisciplinaDAO {

    public void create(Disciplina disciplina) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(disciplina);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void update(Disciplina disciplina) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(disciplina);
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
            Disciplina d = em.find(Disciplina.class, id);
            if (d != null) em.remove(d);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // ✅ CORRIGIDO: Para popular ComboBox (carrega o curso junto)
    public List<Disciplina> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Disciplina> q = em.createQuery(
                    "SELECT DISTINCT d FROM Disciplina d LEFT JOIN FETCH d.curso",
                    Disciplina.class
            );
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    // ✅ ADICIONADO: Para quando precisar das disciplinas COM professores e turmas
    public List<Disciplina> findAllCompleto() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Disciplina> q = em.createQuery(
                    "SELECT DISTINCT d FROM Disciplina d " +
                            "LEFT JOIN FETCH d.curso " +
                            "LEFT JOIN FETCH d.professores",
                    Disciplina.class
            );
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    // ✅ ADICIONADO: Para buscar disciplina específica com tudo carregado
    public Disciplina findByIdCompleto(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Disciplina> q = em.createQuery(
                    "SELECT d FROM Disciplina d " +
                            "LEFT JOIN FETCH d.curso " +
                            "LEFT JOIN FETCH d.professores " +
                            "WHERE d.id = :id",
                    Disciplina.class
            );
            q.setParameter("id", id);
            return q.getSingleResult();
        } catch (Exception e) {
            return null;
        } finally {
            em.close();
        }
    }
}