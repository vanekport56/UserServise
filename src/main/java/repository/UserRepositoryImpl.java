package repository;

import model.User;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.HibernateException;
import until.HibernateUtil;

import java.util.List;
import java.util.Optional;

@Slf4j
public class UserRepositoryImpl implements UserRepository {

    private final SessionFactory sessionFactory;


    public UserRepositoryImpl() {
        this.sessionFactory = HibernateUtil.getSessionFactory();
    }


    public UserRepositoryImpl(String jdbcUrl, String username, String password) {
        this.sessionFactory = HibernateUtil.buildTestSessionFactory(jdbcUrl, username, password);
    }


    public UserRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public User save(User user) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.persist(user);
            tx.commit();
            return user;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            log.error("save failed", e);
            throw e;
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            return Optional.ofNullable(session.get(User.class, id));
        } catch (HibernateException e) {
            log.error("findById failed", e);
            throw e;
        }
    }

    @Override
    public List<User> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("from User", User.class).list();
        } catch (HibernateException e) {
            log.error("findAll failed", e);
            throw e;
        }
    }

    @Override
    public User update(User user) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.merge(user);
            tx.commit();
            return user;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            log.error("update failed", e);
            throw e;
        }
    }

    @Override
    public boolean delete(Long id) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            User u = session.get(User.class, id);
            if (u != null) {
                session.remove(u);
                tx.commit();
                return true;
            } else {
                if (tx != null) tx.rollback();
                return false;
            }
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            log.error("delete failed", e);
            throw e;
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        try (Session session = sessionFactory.openSession()) {
            Long count = session.createQuery(
                            "select count(u.id) from User u where u.email = :email", Long.class)
                    .setParameter("email", email)
                    .uniqueResult();
            return count != null && count > 0;
        } catch (HibernateException e) {
            log.error("existsByEmail failed", e);
            throw e;
        }
    }
}
