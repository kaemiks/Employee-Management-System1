package com.example.javafx_project1.dao;

import com.example.javafx_project1.entity.EmployeeEntity;
import com.example.javafx_project1.model.EmployeeCondition;
import com.example.javafx_project1.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class EmployeeDAO {

    public void save(EmployeeEntity employee) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(employee);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public void update(EmployeeEntity employee) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(employee);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public void delete(EmployeeEntity employee) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.delete(employee);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public EmployeeEntity findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(EmployeeEntity.class, id);
        }
    }

    public List<EmployeeEntity> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM EmployeeEntity", EmployeeEntity.class).list();
        }
    }

    public List<EmployeeEntity> findByGroupId(Long groupId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<EmployeeEntity> query = session.createQuery(
                    "FROM EmployeeEntity e WHERE e.group.id = :groupId", EmployeeEntity.class);
            query.setParameter("groupId", groupId);
            return query.list();
        }
    }

    public List<EmployeeEntity> searchByName(String searchText) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<EmployeeEntity> query = session.createQuery(
                    "FROM EmployeeEntity e WHERE LOWER(e.firstName) LIKE :search OR LOWER(e.lastName) LIKE :search",
                    EmployeeEntity.class);
            query.setParameter("search", "%" + searchText.toLowerCase() + "%");
            return query.list();
        }
    }

    public List<EmployeeEntity> findByCondition(EmployeeCondition condition) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<EmployeeEntity> query = session.createQuery(
                    "FROM EmployeeEntity e WHERE e.condition = :condition", EmployeeEntity.class);
            query.setParameter("condition", condition);
            return query.list();
        }
    }

    public List<EmployeeEntity> findByGroupIdSortedByName(Long groupId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<EmployeeEntity> query = session.createQuery(
                    "FROM EmployeeEntity e WHERE e.group.id = :groupId ORDER BY e.lastName, e.firstName",
                    EmployeeEntity.class);
            query.setParameter("groupId", groupId);
            return query.list();
        }
    }

    public List<EmployeeEntity> findByGroupIdSortedBySalary(Long groupId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<EmployeeEntity> query = session.createQuery(
                    "FROM EmployeeEntity e WHERE e.group.id = :groupId ORDER BY e.salary DESC",
                    EmployeeEntity.class);
            query.setParameter("groupId", groupId);
            return query.list();
        }
    }
}