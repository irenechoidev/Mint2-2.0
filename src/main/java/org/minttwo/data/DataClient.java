package org.minttwo.data;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.Collections;
import java.util.List;

public abstract class DataClient<T> {
    private final Db db;
    private final Class<T> entityClass;

    public DataClient(Db db, Class<T> entityClass) {
        this.db = db;
        this.entityClass = entityClass;
    }

    protected void insert(T data) {
        Transaction transaction = null;
        Session session = db.openSession();

        try {
            transaction = session.beginTransaction();
            session.persist(data);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    protected void update(T data) {
        Transaction transaction = null;
        Session session = db.openSession();

        try {
            transaction = session.beginTransaction();
            session.merge(data);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    protected T getById(String id) {
        Transaction transaction = null;
        Session session = db.openSession();

        try {
            transaction = session.beginTransaction();
            T data = session.get(entityClass, id);
            transaction.commit();
            return data;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    protected List<T> getAll() {
        Transaction transaction = null;
        Session session = db.openSession();

        try {
            transaction = session.beginTransaction();

            CriteriaBuilder builder = session.getCriteriaBuilder();
            CriteriaQuery<T> criteria = builder.createQuery(entityClass);
            criteria.from(entityClass);

            List<T> data = session.createQuery(criteria).list();
            transaction.commit();
            return data;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    protected List<T> getByField(String fieldName, String fieldValue) {
        Transaction transaction = null;
        Session session = db.openSession();

        try {
            transaction = session.beginTransaction();

            CriteriaBuilder builder = session.getCriteriaBuilder();
            CriteriaQuery<T> criteria = builder.createQuery(entityClass);
            Root<T> root = criteria.from(entityClass);
            criteria.select(root).where(builder.equal(root.get(fieldName), fieldValue));

            List<T> data = session.createQuery(criteria).list();
            transaction.commit();
            return data;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    protected T getByUniqueField(String fieldName, String fieldValue) {
        Transaction transaction = null;
        Session session = db.openSession();

        try {
            transaction = session.beginTransaction();

            CriteriaBuilder builder = session.getCriteriaBuilder();
            CriteriaQuery<T> criteria = builder.createQuery(entityClass);
            Root<T> root = criteria.from(entityClass);
            criteria.select(root).where(builder.equal(root.get(fieldName), fieldValue));

            T result = session.createQuery(criteria).uniqueResult();
            transaction.commit();
            return result;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        } finally {
            session.close();
        }
    }
}