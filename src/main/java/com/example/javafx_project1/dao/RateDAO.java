package com.example.javafx_project1.dao;

import com.example.javafx_project1.entity.RateEntity;
import com.example.javafx_project1.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class RateDAO {

    public void save(RateEntity rate) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(rate);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public void update(RateEntity rate) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(rate);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public void delete(RateEntity rate) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.delete(rate);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public RateEntity findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(RateEntity.class, id);
        }
    }

    public List<RateEntity> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM RateEntity", RateEntity.class).list();
        }
    }

    public List<RateEntity> findByGroupId(Long groupId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<RateEntity> query = session.createQuery(
                    "FROM RateEntity r WHERE r.group.id = :groupId ORDER BY r.rateDate DESC",
                    RateEntity.class);
            query.setParameter("groupId", groupId);
            return query.list();
        }
    }

    public Double getAverageRateForGroup(Long groupId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Double> query = session.createQuery(
                    "SELECT AVG(r.rateValue) FROM RateEntity r WHERE r.group.id = :groupId",
                    Double.class);
            query.setParameter("groupId", groupId);
            return query.uniqueResult();
        }
    }

    public Long getCountForGroup(Long groupId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery(
                    "SELECT COUNT(r) FROM RateEntity r WHERE r.group.id = :groupId",
                    Long.class);
            query.setParameter("groupId", groupId);
            return query.uniqueResult();
        }
    }
}