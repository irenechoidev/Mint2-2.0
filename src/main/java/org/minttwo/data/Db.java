package org.minttwo.data;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

public class Db {
    private final SessionFactory sessionFactory;

    public Db(EntityManagerFactory entityManagerFactory) {
        this.sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);
    }

    public Session openSession() {
        return sessionFactory.openSession();
    }
}