package com.example.javafx_project1.dao;

import com.example.javafx_project1.entity.ClassEmployeeEntity;
import com.example.javafx_project1.model.EmployeeCondition;
import com.example.javafx_project1.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.List;

public class ClassEmployeeDAO {

    public void save(ClassEmployeeEntity group) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(group);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public void update(ClassEmployeeEntity group) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(group);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public void delete(ClassEmployeeEntity group) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.delete(group);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public ClassEmployeeEntity findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(ClassEmployeeEntity.class, id);
        }
    }

    public ClassEmployeeEntity findByName(String groupName) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<ClassEmployeeEntity> query = session.createQuery(
                    "FROM ClassEmployeeEntity c WHERE c.groupName = :name", ClassEmployeeEntity.class);
            query.setParameter("name", groupName);
            return query.uniqueResult();
        }
    }

    public List<ClassEmployeeEntity> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM ClassEmployeeEntity", ClassEmployeeEntity.class).list();
        }
    }

    public List<Object[]> getGroupsWithFillPercentage() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT c.id, c.groupName, c.maxEmployees, " +
                    "COUNT(e.id), " +
                    "SUM(CASE WHEN e.condition = :presentCondition THEN 1 ELSE 0 END) " +
                    "FROM ClassEmployeeEntity c " +
                    "LEFT JOIN c.employees e " +
                    "GROUP BY c.id, c.groupName, c.maxEmployees";
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            query.setParameter("presentCondition", EmployeeCondition.OBECNY);
            return query.list();
        }
    }

    // Wykorzystanie Criteria API (punkt 9)
    public List<Object[]> getGroupsWithRateSummary() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Object[]> cq = cb.createQuery(Object[].class);
            Root<ClassEmployeeEntity> root = cq.from(ClassEmployeeEntity.class);

            cq.multiselect(
                    root.get("groupName"),
                    cb.count(root.join("rates", javax.persistence.criteria.JoinType.LEFT)),
                    cb.avg(root.join("rates", javax.persistence.criteria.JoinType.LEFT).get("rateValue"))
            ).groupBy(root.get("groupName"));

            return session.createQuery(cq).getResultList();
        }
    }

    // Eksport do CSV z HQL
    public List<Object[]> getDataForCSVExport() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT c.groupName, e.firstName, e.lastName, e.condition, e.birthYear, e.salary " +
                    "FROM ClassEmployeeEntity c " +
                    "JOIN c.employees e " +
                    "ORDER BY c.groupName, e.lastName";
            return session.createQuery(hql, Object[].class).list();
        }
    }
}