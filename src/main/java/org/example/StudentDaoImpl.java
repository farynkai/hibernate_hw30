package org.example;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;

import java.util.List;

public class StudentDaoImpl implements GenericDao<Student, Long> {
    private final EntityManagerFactory emf;

    public StudentDaoImpl(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public void save(Student entity) {
        try (EntityManager em = emf.createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                em.persist(entity);
                tx.commit();
            } catch (Exception ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new StudentDaoException("Cannot save student %s".formatted(entity), ex);
            }
        }
    }

    @Override
    public Student findById(Long id) {
        try (EntityManager em = emf.createEntityManager()) {
            try {
                return em.find(Student.class, id);
            } catch (Exception ex) {
                throw new StudentDaoException("Cannot find student with id %s".formatted(id), ex);
            }
        }
    }

    @Override
    public Student findByEmail(String email) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(
                            "select s from Student s where s.email = :email", Student.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException ex) {
            throw new StudentDaoException(
                    "Student with email %s was not found".formatted(email), ex);
        } catch (Exception ex) {
            throw new StudentDaoException(
                    "Cannot find student by email %s".formatted(email), ex);
        }
    }

    @Override
    public List<Student> findAll() {
        try (EntityManager em = emf.createEntityManager()) {
            try {
                return em.createQuery(
                        "select s from Student s", Student.class)
                        .getResultList();
            } catch (Exception ex) {
                throw new StudentDaoException("Cannot fetch all students", ex);
            }
        }
    }

    @Override
    public Student update(Student entity) {
        try (EntityManager em = emf.createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Student merged = em.merge(entity);
                tx.commit();
                return merged;
            } catch (Exception ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new StudentDaoException("Cannot update student %s".formatted(entity), ex);
            }
        }
    }

    @Override
    public boolean deleteById(Long id) {
        try (EntityManager em = emf.createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Student entity = em.find(Student.class, id);
                if (entity == null) {
                    tx.commit();
                    return false;
                }
                em.remove(entity);
                tx.commit();
                return true;
            } catch (Exception ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new StudentDaoException("Cannot delete student with id=%d".formatted(id), ex);
            }
        }
    }
}
