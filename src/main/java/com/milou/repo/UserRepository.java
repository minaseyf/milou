package com.milou.repo;

import com.milou.model.User;
import com.milou.service.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class UserRepository {
    public User findByEmail(String email) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery("from User u where u.email = :e", User.class)
                    .setParameter("e", email)
                    .uniqueResult();
        }
    }

    public User save(User user) {
        Transaction tx = null;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            tx = s.beginTransaction();
            s.persist(user);
            tx.commit();
            return user;
        } catch (Exception e) {
            if (tx != null)
                tx.rollback();
            throw e;
        }
    }
}
